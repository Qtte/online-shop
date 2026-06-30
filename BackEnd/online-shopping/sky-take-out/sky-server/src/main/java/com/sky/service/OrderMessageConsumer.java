package com.sky.service;

import com.rabbitmq.client.Channel;
import com.sky.dto.OrderCreateMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderMessageConsumer {

    private static final int MAX_CANCEL_RETRY_TIMES = 3;

    @Autowired
    private OrderService orderService;

    @RabbitListener(queues = "${sky.rabbitmq.order-create-queue:order.create.queue}")
    public void handleOrderCreate(OrderCreateMessage orderCreateMessage, Message message, Channel channel) {
        try {
            log.info("Receive async order create message, orderToken={}, userId={}, goodsId={}",
                    orderCreateMessage.getOrderToken(),
                    orderCreateMessage.getUserId(),
                    orderCreateMessage.getGoodsId());
            orderService.processOrderCreateMessage(orderCreateMessage);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("Handle async order create message failed, manual compensation required, orderToken={}",
                    orderCreateMessage == null ? null : orderCreateMessage.getOrderToken(), e);
            nackWithoutRequeue(message, channel);
        }
    }

    @RabbitListener(queues = "${sky.rabbitmq.order-dead-letter-queue:order.dead.letter.queue}")
    public void handleOrderTimeoutCancel(Long orderId, Message message, Channel channel) {
        try {
            log.info("Receive order timeout cancel message, orderId={}", orderId);
            cancelTimeoutOrderWithRetry(orderId);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("Handle order timeout cancel message failed, manual compensation required, orderId={}", orderId, e);
            nackWithoutRequeue(message, channel);
        }
    }

    private void cancelTimeoutOrderWithRetry(Long orderId) {
        for (int attempt = 1; attempt <= MAX_CANCEL_RETRY_TIMES; attempt++) {
            try {
                orderService.cancelOrder(orderId, "超时未支付自动取消订单");
                return;
            } catch (Exception e) {
                if (attempt == MAX_CANCEL_RETRY_TIMES) {
                    throw e;
                }
                log.warn("Order timeout cancel failed, retrying attempt={}, orderId={}", attempt + 1, orderId, e);
            }
        }
    }

    private void nackWithoutRequeue(Message message, Channel channel) {
        try {
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        } catch (Exception nackException) {
            log.error("Reject RabbitMQ message failed", nackException);
        }
    }
}
