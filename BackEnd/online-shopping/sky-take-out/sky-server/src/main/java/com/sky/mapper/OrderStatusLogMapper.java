package com.sky.mapper;

import com.sky.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderStatusLogMapper {

    void insert(OrderStatusLog log);
}
