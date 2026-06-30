package com.sky.controller.common;

import com.sky.entity.OrderDetail;
import com.sky.result.Result;
import com.sky.service.OrderDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/common/order_detail")
@Api(tags = "C端订单详情相关接口")
@Slf4j
public class OrderDetailController {

    @Autowired
    private OrderDetailService orderDetailService;

    @GetMapping
    @ApiOperation(value = "根据订单id查询订单内容")
    public Result<List<OrderDetail>> query(Long orderId) {
        log.info("查看订单内容, orderId: {}", orderId);
        List<OrderDetail> orderDetailList = orderDetailService.getById(orderId);
        return Result.success(orderDetailList);
    }
}
