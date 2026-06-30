package com.sky.mapper;

import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.vo.OrderSubmitVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderDetailMapper {
    /**
     * 批量插入订单商品数据
     * @param orderDetailList
     */
    void insertBatch(List<OrderDetail> orderDetailList);



    /**
     * 根据订单id查询订单信息
     */
    @Select("select * from order_detail_1 where order_id = #{orderId}")
    List<OrderDetail> getById(Long orderId);



}
