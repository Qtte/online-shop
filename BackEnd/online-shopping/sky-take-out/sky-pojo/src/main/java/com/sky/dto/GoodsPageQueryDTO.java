package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class GoodsPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private String name;

    //分类id
    private Integer categoryId;

    //分类名称
    private String categoryName;

    //状态 0表示禁用 1表示启用
    private Integer status;

}
