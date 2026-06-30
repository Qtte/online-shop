package com.sky.service;

import com.sky.dto.BuyDTO;
import com.sky.dto.OrderCreateMessage;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.vo.OrderSubmitVO;

import java.util.List;

public interface OrderService {

    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    void submitOrderSingle(BuyDTO buyDTO);

    void processOrderCreateMessage(OrderCreateMessage orderCreateMessage);

    List<OrderSubmitVO> list();

    void updateOrder(Long id);

    void cancelOrder(Long orderId, String reason);

    void handlePaymentSuccess(Long orderId);

    void confirmDelivery(Long orderId);

    void confirmOrderCompletion(Long orderId);

    void requestRefund(Long orderId, String reason);
}
