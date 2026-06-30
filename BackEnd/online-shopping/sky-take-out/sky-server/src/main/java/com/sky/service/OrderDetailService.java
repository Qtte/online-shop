package com.sky.service;

import com.sky.entity.OrderDetail;

import java.util.List;

public interface OrderDetailService {

    List<OrderDetail> getById(Long orderId);
}
