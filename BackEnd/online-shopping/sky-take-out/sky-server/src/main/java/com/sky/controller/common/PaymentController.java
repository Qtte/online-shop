package com.sky.controller.common;

import com.sky.result.Result;
import com.sky.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/common/payment")
@Api(tags = "支付回调相关接口")
@Slf4j
public class PaymentController {
    @Autowired
    private OrderService orderService;

    @PostMapping("/notify")
    @ApiOperation(value = "支付成功回调通知")
    public Result<String> paymentNotify(@RequestParam Long orderId) {
        log.info("收到支付成功回调通知，订单ID: {}", orderId);
        try {
            orderService.handlePaymentSuccess(orderId);
            return Result.success("success");
        } catch (Exception e) {
            log.error("处理支付回调失败，订单ID: {}", orderId, e);
            return Result.error("处理失败");
        }
    }
}
