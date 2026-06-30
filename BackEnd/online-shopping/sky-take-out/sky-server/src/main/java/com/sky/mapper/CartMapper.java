package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CartMapper {
    /**
     * 动态查询商品
     * @param shoppingCart
     * @return
     */
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 根据id修改商品数量
     * @param shoppingCart
     */
    @Update("update cart set number = #{number} where id = #{id}")
    void updateNumberById(ShoppingCart shoppingCart);

    /**
     * 新增商品或套餐
     * @param shoppingCart
     */
    @Insert("insert into cart(name, image, number,user_id,goods_id, amount, create_time) " +
            "VALUES(#{name},#{image},#{number},#{userId},#{goodsId},#{amount},#{createTime}) ")
    void insert(ShoppingCart shoppingCart);

    /**
     * 动态删除购物车数据
     * @param shoppingCart
     */
    void delete(ShoppingCart shoppingCart);
}
