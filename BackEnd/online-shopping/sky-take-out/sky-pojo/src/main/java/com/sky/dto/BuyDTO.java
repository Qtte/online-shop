package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BuyDTO implements Serializable {
    //地址簿id
    private Long addressId;
    //商品id
    private Long goodsId;
    //商品数量
    private Integer number;
    //用户id
    private Long userId;
    //总价
    private BigDecimal amount;
}
