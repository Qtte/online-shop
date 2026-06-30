package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface CartService {
    /**
     * 添加商品至购物车
     * @param goodsId
     */
 void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查询购物车数据
     * @param goodsId
     * @return
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 清空购物车数据
     * @param currentId
     */
    void cleanShoppingCart();

    /**
     * 删除购物车数据
     * @param shoppingCartDTO
     */
    void subShoppingCart(ShoppingCartDTO shoppingCartDTO);
}
