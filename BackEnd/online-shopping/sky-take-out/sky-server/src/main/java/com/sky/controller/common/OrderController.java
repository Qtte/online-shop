package com.sky.controller.common;

import com.sky.annotation.PreventDuplicateSubmit;
import com.sky.dto.BuyDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userOrderController")
@RequestMapping("/common/order")
@Api(tags = "订单相关接口")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/submit")
    @ApiOperation(value = "购物车下单")
    @PreventDuplicateSubmit(expireSeconds = 10)
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO orderSubmitDTO) {
        log.info("用户下单, 参数: {}", orderSubmitDTO);
        OrderSubmitVO orderSubmitVO = orderService.submitOrder(orderSubmitDTO);
        return Result.success(orderSubmitVO);
    }

    @PostMapping("/buy")
    @ApiOperation(value = "立即购买")
    @PreventDuplicateSubmit(expireSeconds = 10)
    public Result<Void> buy(@RequestBody BuyDTO buyDTO) {
        log.info("立即购买, 参数: {}", buyDTO);
        orderService.submitOrderSingle(buyDTO);
        return Result.success();
    }

    @GetMapping
    @ApiOperation(value = "查询订单列表")
    public Result<List<OrderSubmitVO>> list() {
        log.info("查询订单列表");
        List<OrderSubmitVO> orderSubmitVOList = orderService.list();
        return Result.success(orderSubmitVOList);
    }

    @PutMapping
    @ApiOperation(value = "管理员接单")
    public Result<Void> accept(@RequestParam Long id) {
        log.info("管理员接单, id: {}", id);
        orderService.updateOrder(id);
        return Result.success();
    }

    @PostMapping("/cancel")
    @ApiOperation(value = "取消订单")
    public Result<Void> cancel(@RequestParam Long orderId,
                               @RequestParam(required = false) String reason) {
        log.info("取消订单, orderId: {}, reason: {}", orderId, reason);
        orderService.cancelOrder(orderId, reason == null || reason.trim().isEmpty() ? "用户取消订单" : reason);
        return Result.success();
    }

    @PostMapping("/delivery")
    @ApiOperation(value = "管理员发货")
    public Result<Void> delivery(@RequestParam Long orderId) {
        log.info("管理员发货, orderId: {}", orderId);
        orderService.confirmDelivery(orderId);
        return Result.success();
    }

    @PostMapping("/complete")
    @ApiOperation(value = "用户确认收货")
    public Result<Void> complete(@RequestParam Long orderId) {
        log.info("用户确认收货, orderId: {}", orderId);
        orderService.confirmOrderCompletion(orderId);
        return Result.success();
    }

    @PostMapping("/refund")
    @ApiOperation(value = "申请退款")
    public Result<Void> refund(@RequestParam Long orderId,
                               @RequestParam(required = false) String reason) {
        log.info("申请退款, orderId: {}, reason: {}", orderId, reason);
        orderService.requestRefund(orderId, reason == null || reason.trim().isEmpty() ? "用户申请退款" : reason);
        return Result.success();
    }
}
