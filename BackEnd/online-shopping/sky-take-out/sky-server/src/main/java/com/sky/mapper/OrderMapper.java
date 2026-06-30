package com.sky.mapper;

import com.sky.entity.Orders;
import com.sky.vo.OrderSubmitVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {
    /**
     * 新增订单
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 查看订单
     * @param userId
     * @return
     */
//    @Select("select * from `order` where user_id = #{userId}")
    List<OrderSubmitVO> getByUserId(Long userId);

    @Select("select count(1) from `order` where id = #{orderId} and user_id = #{userId}")
    Integer countByIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);

    /**
     * 订单发货
     * @param id
     */
    @Update("update `order` set status = 1 where id = #{id}")
    void updateById(Long id);

    /**
     * 从原状态切换到新状态
     * @param orderId
     * @param newStatus 订单新状态
     * @param expectedStatus 订单原状态
     * @param reason 状态切换原因
     * @return
     */
    @Update("update `order` set status = #{newStatus}, cancel_time = now(), " +
            "cancel_reason = #{reason} where id = #{orderId} and status = #{expectedStatus}")
    int updateStatusWithCondition(@Param("orderId") Long orderId,
                                  @Param("newStatus") Integer newStatus,
                                  @Param("expectedStatus") Integer expectedStatus,
                                  @Param("reason") String reason);

    @Update("update `order` set status = #{newStatus} where id = #{orderId} and status = #{expectedStatus}")
    int updateStatusOnlyWithCondition(@Param("orderId") Long orderId,
                                      @Param("newStatus") Integer newStatus,
                                      @Param("expectedStatus") Integer expectedStatus);

    /**
     * 根据订单ID获取订单
     * @param orderId
     * @return
     */
    @Select("select * from `order` where id = #{orderId}")
    Orders getByOrderId(@Param("orderId") Long orderId);

    @Select("select * from `order` where idempotent_key = #{idempotentKey} limit 1")
    Orders getByIdempotentKey(@Param("idempotentKey") String idempotentKey);

    /**
     * 更新订单状态和支付时间
     * @param id
     * @param status
     * @param payTime
     */
    @Update("update `order` set status = #{status}, pay_time = #{payTime} where id = #{id}")
    void updateOrderStatus(@Param("id") Long id,
                           @Param("status") Integer status,
                           @Param("payTime") LocalDateTime payTime);

    /**
     * 查询小于超时时间的订单
     * @param timeoutThreshold
     * @param status
     * @return
     */
    @Select("select * from `order` where status = #{status} and order_time < #{timeoutThreshold}")
    List<Orders> getTimeoutOrders(@Param("timeoutThreshold") LocalDateTime timeoutThreshold,
                                  @Param("status") Integer status);

    /**
     * 根据订单ID和状态查询订单
     */
    @Select("select * from `order` where id = #{orderId} and status = #{status}")
    Orders getByOrderIdAndStatus(@Param("orderId") Long orderId, @Param("status") Integer status);


}
