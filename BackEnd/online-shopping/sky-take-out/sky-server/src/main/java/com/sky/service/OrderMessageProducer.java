package com.sky.service;

import com.sky.dto.OrderCreateMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderMessageProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${sky.rabbitmq.order-delay-exchange:order.delay.exchange}")
    private String orderDelayExchangeName;

    @Value("${sky.rabbitmq.order-delay-routing-key:order.delay.routing.key}")
    private String orderDelayRoutingKey;

    @Value("${sky.rabbitmq.order-create-exchange:order.create.exchange}")
    private String orderCreateExchangeName;

    @Value("${sky.rabbitmq.order-create-routing-key:order.create.routing.key}")
    private String orderCreateRoutingKey;

    public void sendOrderDelayCancelMessage(Long orderId) {
        log.info("Send order timeout cancel message, orderId={}", orderId);
        rabbitTemplate.convertAndSend(
                orderDelayExchangeName,
                orderDelayRoutingKey,
                orderId
        );
    }

    public void sendOrderCreateMessage(OrderCreateMessage orderCreateMessage) {
        log.info("Send async order create message, orderToken={}, userId={}, goodsId={}",
                orderCreateMessage.getOrderToken(),
                orderCreateMessage.getUserId(),
                orderCreateMessage.getGoodsId());
        rabbitTemplate.convertAndSend(
                orderCreateExchangeName,
                orderCreateRoutingKey,
                orderCreateMessage
        );
    }
}
