package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.OrderDetail;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.service.OrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderDetailServiceImpl implements OrderDetailService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public List<OrderDetail> getById(Long orderId) {
        if (!"admin".equals(BaseContext.getCurrentRole())) {
            Integer count = orderMapper.countByIdAndUserId(orderId, BaseContext.getCurrentId());
            if (count == null || count == 0) {
                throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
            }
        }
        return orderDetailMapper.getById(orderId);
    }
}
