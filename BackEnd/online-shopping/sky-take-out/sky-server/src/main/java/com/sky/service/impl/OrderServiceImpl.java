package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.BuyDTO;
import com.sky.dto.OrderCreateMessage;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Goods;
import com.sky.entity.OrderDetail;
import com.sky.entity.OrderStatusLog;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.BaseException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressMapper;
import com.sky.mapper.CartMapper;
import com.sky.mapper.GoodsMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.OrderStatusLogMapper;
import com.sky.service.OrderMessageProducer;
import com.sky.service.OrderService;
import com.sky.service.RedisStockService;
import com.sky.vo.OrderSubmitVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.LockSupport;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private static final int MAX_STOCK_RETRY_TIMES = 10;
    private static final long MIN_STOCK_RETRY_BACKOFF_MILLIS = 5L;
    private static final long MAX_STOCK_RETRY_BACKOFF_MILLIS = 15L;

    @Value("${sky.order.timeout-minutes:30}")
    private Integer orderTimeoutMinutes;

    @Value("${sky.order.async-create-enabled:true}")
    private Boolean asyncCreateEnabled;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderStatusLogMapper orderStatusLogMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrderMessageProducer messageProducer;

    @Autowired
    private RedisStockService redisStockService;

    @Override
    @Transactional
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        Long currentId = BaseContext.getCurrentId();
        AddressBook address = getCurrentUserAddress(ordersSubmitDTO.getAddressId(), currentId);
        List<ShoppingCart> shoppingCartList = getCurrentUserCart(currentId);

        validateAndDeductStock(shoppingCartList);

        Orders orders = buildCartCheckoutOrder(ordersSubmitDTO, address, currentId, shoppingCartList);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPayStatus(Orders.UN_PAID);
        orderMapper.insert(orders);

        List<OrderDetail> orderDetailList = buildOrderDetailsFromCart(orders.getId(), shoppingCartList);
        orderDetailMapper.insertBatch(orderDetailList);

        clearCurrentUserCart(currentId);
        messageProducer.sendOrderDelayCancelMessage(orders.getId());

        return buildSubmitVO(orders);
    }

    @Override
    @Transactional
    public void submitOrderSingle(BuyDTO buyDTO) {
        Long currentId = BaseContext.getCurrentId();
        AddressBook address = getCurrentUserAddress(buyDTO.getAddressId(), currentId);
        Goods goods = goodsMapper.getById(buyDTO.getGoodsId());
        if (goods == null) {
            throw new OrderBusinessException("商品不存在");
        }
        if (goods.getStock() == null || goods.getStock() < buyDTO.getNumber()) {
            throw new OrderBusinessException(buildStockNotEnoughMessage(goods, goods.getName()));
        }

        // 如果不是异步创建，则交给同步创建订单的方法
        if (!Boolean.TRUE.equals(asyncCreateEnabled)) {
            createSingleOrderSynchronously(buyDTO, address, currentId, goods);
            return;
        }

        String orderToken = UUID.randomUUID().toString().replace("-", "");
        boolean redisDeducted = false;
        try {
            if (!redisStockService.preDeduct(goods.getId(), buyDTO.getNumber())) {
                Goods latestGoods = goodsMapper.getById(goods.getId());
                throw new OrderBusinessException(buildStockNotEnoughMessage(latestGoods != null ? latestGoods : goods, goods.getName()));
            }
            redisDeducted = true;

            // 创建消息
            OrderCreateMessage orderCreateMessage = OrderCreateMessage.builder()
                    .orderToken(orderToken)
                    .userId(currentId)
                    .addressId(buyDTO.getAddressId())
                    .goodsId(goods.getId())
                    .quantity(buyDTO.getNumber())
                    .build();
            // 将消息传入订单创建队列
            messageProducer.sendOrderCreateMessage(orderCreateMessage);
        } catch (RuntimeException ex) {
            if (redisDeducted) {
                redisStockService.rollbackDeduct(goods.getId(), buyDTO.getNumber());
            }
            throw ex;
        }
    }

    // 同步创建订单
    private void createSingleOrderSynchronously(BuyDTO buyDTO, AddressBook address, Long currentId, Goods goods) {
        Goods currentGoods = deductStockAtomically(goods.getId(), buyDTO.getNumber(), goods.getName());

        Orders orders = buildSingleGoodsOrder(
                buyDTO,
                address,
                currentId,
                currentGoods,
                null
        );
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPayStatus(Orders.UN_PAID);
        orderMapper.insert(orders);

        List<OrderDetail> orderDetailList = new ArrayList<>();
        orderDetailList.add(buildOrderDetailFromGoods(orders.getId(), currentGoods, buyDTO.getNumber()));
        orderDetailMapper.insertBatch(orderDetailList);

        // 将消息放入延时队列
        messageProducer.sendOrderDelayCancelMessage(orders.getId());
    }

    //  MQ 消费者调用的核心方
    @Override
    @Transactional
    public void processOrderCreateMessage(OrderCreateMessage orderCreateMessage) {
        // 幂等校验，通过 orderToken 查 DB，已存在则跳过（防止重复消费）
        Orders existingOrder = orderMapper.getByIdempotentKey(orderCreateMessage.getOrderToken());
        if (existingOrder != null) {
            log.info("Skip duplicated order create message, orderToken={}, orderId={}",
                    orderCreateMessage.getOrderToken(), existingOrder.getId());
            return;
        }

        // 校验地址
        AddressBook address = addressMapper.getByIdAndUserId(
                orderCreateMessage.getAddressId(),
                orderCreateMessage.getUserId()
        );
        if (address == null) {
            redisStockService.rollbackDeduct(orderCreateMessage.getGoodsId(), orderCreateMessage.getQuantity());
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        // 校验商品
        Goods goods = goodsMapper.getById(orderCreateMessage.getGoodsId());
        if (goods == null) {
            redisStockService.rollbackDeduct(orderCreateMessage.getGoodsId(), orderCreateMessage.getQuantity());
            throw new OrderBusinessException("商品不存在");
        }

        // 数据库扣库存
        boolean redisRolledBack = false;
        try {
            int deductResult = goodsMapper.deductStock(
                    orderCreateMessage.getGoodsId(),
                    orderCreateMessage.getQuantity()
            );

            // deductStock 失败 → 回滚 Redis 库存
            if (deductResult <= 0) {
                redisStockService.rollbackDeduct(orderCreateMessage.getGoodsId(), orderCreateMessage.getQuantity());
                redisRolledBack = true;
                Goods latestGoods = goodsMapper.getById(orderCreateMessage.getGoodsId());
                // 抛出库存不足错误
                throw new OrderBusinessException(buildStockNotEnoughMessage(latestGoods != null ? latestGoods : goods, goods.getName()));
            }

            // 如果库存充足，则写入订单（状态：待支付）
            BuyDTO buyDTO = new BuyDTO();
            buyDTO.setAddressId(orderCreateMessage.getAddressId());
            buyDTO.setGoodsId(orderCreateMessage.getGoodsId());
            buyDTO.setNumber(orderCreateMessage.getQuantity());

            Orders orders = buildSingleGoodsOrder(
                    buyDTO,
                    address,
                    orderCreateMessage.getUserId(),
                    goods,
                    orderCreateMessage.getOrderToken()
            );
            orders.setStatus(Orders.PENDING_PAYMENT);
            orders.setPayStatus(Orders.UN_PAID);
            orderMapper.insert(orders);

            // 写入订单明细
            List<OrderDetail> orderDetailList = new ArrayList<>();
            orderDetailList.add(buildOrderDetailFromGoods(orders.getId(), goods, orderCreateMessage.getQuantity()));
            orderDetailMapper.insertBatch(orderDetailList);

            // 发送延迟取消消息（30分钟超时自动取消）
            messageProducer.sendOrderDelayCancelMessage(orders.getId());
        } catch (RuntimeException ex) {
            // catch：任何异常 → 回滚 Redis 库存 → 重新抛出
            if (!redisRolledBack) {
                redisStockService.rollbackDeduct(orderCreateMessage.getGoodsId(), orderCreateMessage.getQuantity());
            }
            throw ex;
        }
    }

    @Override
    public List<OrderSubmitVO> list() {
        Long userId = "admin".equals(BaseContext.getCurrentRole()) ? null : BaseContext.getCurrentId();
        return orderMapper.getByUserId(userId);
    }

    @Override
    @Transactional
    public void updateOrder(Long id) {
        if (!"admin".equals(BaseContext.getCurrentRole())) {
            throw new BaseException("无权限操作");
        }

        Orders order = orderMapper.getByOrderId(id);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        if (!Orders.TO_BE_CONFIRMED.equals(order.getStatus())) {
            throw new OrderBusinessException("当前订单状态不允许接单");
        }

        int result = orderMapper.updateStatusOnlyWithCondition(
                id,
                Orders.CONFIRMED,
                Orders.TO_BE_CONFIRMED
        );

        if (result <= 0) {
            throw new OrderBusinessException("接单失败");
        }

        logOrderStatusChange(id, Orders.TO_BE_CONFIRMED, Orders.CONFIRMED, "管理员接单");
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, String reason) {
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getByOrderId(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        boolean systemTask = userId == null && BaseContext.getCurrentRole() == null;
        boolean adminOperator = "admin".equals(BaseContext.getCurrentRole());
        if (!systemTask && !adminOperator && !order.getUserId().equals(userId)) {
            throw new OrderBusinessException("无权限操作此订单");
        }

        if (systemTask) {
            if (!Orders.PENDING_PAYMENT.equals(order.getStatus())) {
                log.info("Skip timeout cancellation because order state changed, orderId={}, status={}",
                        orderId, order.getStatus());
                return;
            }
        } else if (!Orders.PENDING_PAYMENT.equals(order.getStatus())
                && !Orders.TO_BE_CONFIRMED.equals(order.getStatus())) {
            throw new OrderBusinessException("订单状态不允许取消");
        }

        int result = orderMapper.updateStatusWithCondition(
                orderId,
                Orders.CANCELLED,
                order.getStatus(),
                reason
        );

        if (result <= 0 && systemTask) {
            log.info("Skip timeout cancellation because update condition missed, orderId={}", orderId);
            return;
        }

        if (result <= 0) {
            throw new OrderBusinessException("取消订单失败");
        }

        restoreStock(order);

        logOrderStatusChange(orderId, order.getStatus(), Orders.CANCELLED, reason);
    }

    public void autoCancelTimeoutOrders() {
        log.info("开始执行超时订单取消任务");
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(orderTimeoutMinutes);
        List<Orders> timeoutOrders = orderMapper.getTimeoutOrders(timeoutThreshold, Orders.PENDING_PAYMENT);

        if (timeoutOrders.isEmpty()) {
            log.info("没有超时订单需要处理");
            return;
        }

        log.info("发现 {} 个超时订单，开始取消", timeoutOrders.size());
        for (Orders order : timeoutOrders) {
            try {
                cancelOrder(order.getId(), "超时未支付自动取消订单");
            } catch (Exception e) {
                log.error("取消订单 {} 失败", order.getId(), e);
            }
        }
        log.info("超时订单取消任务执行完成");
    }

    @Override
    public void handlePaymentSuccess(Long orderId) {
        Orders order = orderMapper.getByOrderId(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        if (!Orders.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new OrderBusinessException("订单状态不允许支付");
        }

        orderMapper.updateOrderStatus(
                orderId,
                Orders.TO_BE_CONFIRMED,
                LocalDateTime.now()
        );

        logOrderStatusChange(orderId, Orders.PENDING_PAYMENT, Orders.TO_BE_CONFIRMED, "支付成功");
    }

    @Override
    public void confirmDelivery(Long orderId) {
        if (!"admin".equals(BaseContext.getCurrentRole())) {
            throw new OrderBusinessException("只有管理员可以发货");
        }

        Orders order = orderMapper.getByOrderId(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        if (!Orders.CONFIRMED.equals(order.getStatus())) {
            throw new OrderBusinessException("订单状态不允许发货");
        }

        int result = orderMapper.updateStatusOnlyWithCondition(
                orderId,
                Orders.DELIVERY_IN_PROGRESS,
                Orders.CONFIRMED
        );

        if (result <= 0) {
            throw new OrderBusinessException("发货失败");
        }

        logOrderStatusChange(orderId, Orders.CONFIRMED, Orders.DELIVERY_IN_PROGRESS, "管理员发货");
    }

    @Override
    public void confirmOrderCompletion(Long orderId) {
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getByOrderId(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException("无权限操作此订单");
        }

        if (!Orders.DELIVERY_IN_PROGRESS.equals(order.getStatus())) {
            throw new OrderBusinessException("订单状态不允许确认收货");
        }

        int result = orderMapper.updateStatusOnlyWithCondition(
                orderId,
                Orders.COMPLETED,
                Orders.DELIVERY_IN_PROGRESS
        );

        if (result <= 0) {
            throw new OrderBusinessException("确认收货失败");
        }

        logOrderStatusChange(orderId, Orders.DELIVERY_IN_PROGRESS, Orders.COMPLETED, "用户确认收货");
    }

    @Override
    public void requestRefund(Long orderId, String reason) {
        Long userId = BaseContext.getCurrentId();
        Orders order = orderMapper.getByOrderId(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException("无权限操作此订单");
        }

        if (Orders.PENDING_PAYMENT.equals(order.getStatus())
                || Orders.CANCELLED.equals(order.getStatus())
                || Orders.COMPLETED.equals(order.getStatus())) {
            throw new OrderBusinessException("订单状态不允许申请退款");
        }

        orderMapper.updateOrderStatus(
                orderId,
                Orders.CANCELLED,
                LocalDateTime.now()
        );

        logOrderStatusChange(orderId, order.getStatus(), Orders.CANCELLED, "申请退款: " + reason);
        restoreStock(order);
    }

    private AddressBook getCurrentUserAddress(Long addressBookId, Long currentId) {
        AddressBook address = addressMapper.getByIdAndUserId(addressBookId, currentId);
        if (address == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        return address;
    }

    private List<ShoppingCart> getCurrentUserCart(Long currentId) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(currentId);
        List<ShoppingCart> shoppingCartList = cartMapper.list(shoppingCart);
        if (shoppingCartList == null || shoppingCartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        return shoppingCartList;
    }

    private Orders buildCartCheckoutOrder(OrdersSubmitDTO ordersSubmitDTO, AddressBook address,
                                          Long currentId, List<ShoppingCart> shoppingCartList) {
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setAmount(calculateCartAmount(shoppingCartList));
        orders.setOrderTime(LocalDateTime.now());
        orders.setAddress(address.getDetail());
        orders.setUserId(currentId);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(address.getPhone());
        orders.setConsignee(address.getConsignee());
        return orders;
    }

    private Orders buildSingleGoodsOrder(BuyDTO buyDTO, AddressBook address, Long currentId, Goods goods, String orderToken) {
        Orders orders = new Orders();
        orders.setAmount(goods.getPrice().multiply(BigDecimal.valueOf(buyDTO.getNumber())));
        orders.setAddressId(buyDTO.getAddressId());
        orders.setOrderTime(LocalDateTime.now());
        orders.setAddress(address.getDetail());
        orders.setUserId(currentId);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(address.getPhone());
        orders.setConsignee(address.getConsignee());
        orders.setIdempotentKey(orderToken);
        return orders;
    }

    private BigDecimal calculateCartAmount(List<ShoppingCart> shoppingCartList) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ShoppingCart shoppingCart : shoppingCartList) {
            BigDecimal currentAmount = shoppingCart.getAmount()
                    .multiply(BigDecimal.valueOf(shoppingCart.getNumber()));
            totalAmount = totalAmount.add(currentAmount);
        }
        return totalAmount;
    }

    private List<OrderDetail> buildOrderDetailsFromCart(Long orderId, List<ShoppingCart> shoppingCartList) {
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cartItem : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cartItem, orderDetail);
            orderDetail.setOrderId(orderId);
            orderDetailList.add(orderDetail);
        }
        return orderDetailList;
    }

    private OrderDetail buildOrderDetailFromGoods(Long orderId, Goods goods, Integer number) {
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setName(goods.getName());
        orderDetail.setImage(goods.getImage());
        orderDetail.setGoodsId(goods.getId());
        orderDetail.setAmount(goods.getPrice());
        orderDetail.setOrderId(orderId);
        orderDetail.setNumber(number);
        return orderDetail;
    }

    private void clearCurrentUserCart(Long currentId) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(currentId);
        cartMapper.delete(shoppingCart);
    }

    private OrderSubmitVO buildSubmitVO(Orders orders) {
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .number(orders.getNumber())
                .amount(orders.getAmount())
                .orderTime(orders.getOrderTime())
                .status(orders.getStatus())
                .consignee(orders.getConsignee())
                .addressId(orders.getAddressId())
                .build();
    }

    private void validateAndDeductStock(List<ShoppingCart> shoppingCartList) {
        for (ShoppingCart cartItem : shoppingCartList) {
            deductStockAtomically(cartItem.getGoodsId(), cartItem.getNumber(), cartItem.getName());
        }
    }

    private Goods deductStockAtomically(Long goodsId, Integer quantity, String goodsName) {
        Goods goods = goodsMapper.getById(goodsId);
        if (goods == null) {
            throw new OrderBusinessException("商品不存在");
        }
        if (goods.getStock() == null || goods.getStock() < quantity) {
            throw new OrderBusinessException(buildStockNotEnoughMessage(goods, goodsName));
        }

        int deductResult = goodsMapper.deductStock(goodsId, quantity);
        if (deductResult > 0) {
            return goods;
        }

        Goods latestGoods = goodsMapper.getById(goodsId);
        throw new OrderBusinessException(buildStockNotEnoughMessage(latestGoods != null ? latestGoods : goods, goodsName));
    }

    private Goods deductStockWithOptimisticLock(Long goodsId, Integer quantity, String goodsName) {
        for (int retry = 0; retry < MAX_STOCK_RETRY_TIMES; retry++) {
            Goods goods = goodsMapper.getById(goodsId);
            if (goods == null) {
                throw new OrderBusinessException("商品不存在");
            }
            if (goods.getStock() == null || goods.getStock() < quantity) {
                throw new OrderBusinessException(buildStockNotEnoughMessage(goods, goodsName));
            }

            int currentVersion = goods.getVersion() == null ? 0 : goods.getVersion();
            int deductResult = goodsMapper.deductStock(goodsId, quantity);
            if (deductResult > 0) {
                return goods;
            }

            if (retry < MAX_STOCK_RETRY_TIMES - 1) {
                backoffBeforeRetry(retry);
            }
        }

        throw new OrderBusinessException(buildRetryFailedMessage(goodsName));
    }

    private void backoffBeforeRetry(int retry) {
        long randomBackoffMillis = ThreadLocalRandom.current()
                .nextLong(MIN_STOCK_RETRY_BACKOFF_MILLIS, MAX_STOCK_RETRY_BACKOFF_MILLIS + 1);
        long totalBackoffMillis = randomBackoffMillis + retry * MIN_STOCK_RETRY_BACKOFF_MILLIS;
        LockSupport.parkNanos(totalBackoffMillis * 1_000_000L);
    }

    private String buildStockNotEnoughMessage(Goods goods, String fallbackName) {
        String goodsName = goods != null && goods.getName() != null ? goods.getName() : fallbackName;
        return "商品【" + goodsName + "】库存不足";
    }

    private String buildRetryFailedMessage(String goodsName) {
        if (goodsName == null || goodsName.isEmpty()) {
            return "当前下单人数较多，请稍后重试";
        }
        return "商品【" + goodsName + "】下单人数较多，请稍后重试";
    }

    private void restoreStock(Orders order) {
        List<OrderDetail> orderDetails = orderDetailMapper.getById(order.getId());
        for (OrderDetail detail : orderDetails) {
            goodsMapper.restoreStock(detail.getGoodsId(), detail.getNumber());
            if (order.getIdempotentKey() != null && !order.getIdempotentKey().isEmpty()) {
                redisStockService.rollbackDeduct(detail.getGoodsId(), detail.getNumber());
            }
        }
    }

    private void logOrderStatusChange(Long orderId, Integer oldStatus, Integer newStatus, String remark) {
        String operatorType = "system";
        Long operatorId = null;

        if ("admin".equals(BaseContext.getCurrentRole())) {
            operatorType = "admin";
            operatorId = BaseContext.getCurrentId();
        } else if (BaseContext.getCurrentId() != null) {
            operatorType = "user";
            operatorId = BaseContext.getCurrentId();
        }

        OrderStatusLog statusLog = OrderStatusLog.builder()
                .orderId(orderId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .operatorType(operatorType)
                .operatorId(operatorId)
                .remark(remark)
                .createTime(LocalDateTime.now())
                .build();

        orderStatusLogMapper.insert(statusLog);
        log.info("订单 {} 状态变更: {} -> {}, 原因: {}", orderId, oldStatus, newStatus, remark);
    }
}
