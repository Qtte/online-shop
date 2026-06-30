package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 广告
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Advertisement implements Serializable {
    private static final long serialVersionUID = 1L;
    //广告id
    private Integer id;

    //广告名
    private String name;

    //广告图片路径
    private String image;
}
