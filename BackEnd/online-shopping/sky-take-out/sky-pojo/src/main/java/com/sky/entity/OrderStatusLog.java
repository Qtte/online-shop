package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 订单id
    private Long orderId;

    // 状态变更前的状态
    private Integer oldStatus;

    // 状态变更后的状态
    private Integer newStatus;

    // 操作人类型(user: 用户, admin: 管理员, system: 系统)
    private String operatorType;

    // 操作人ID
    private Long operatorId;

    // 状态变更原因
    private String remark;

    // 创建时间
    private LocalDateTime createTime;
}
