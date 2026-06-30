package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.CartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/cart")
@Slf4j
@Api(tags = "C窜购物车接口")
public class CartContoller {
    @Autowired
    private CartService cartService;

    /**
     * 新增数据到购物车
     * @param goodsId
     * @return
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增数据到购物车")
    public Result add(@RequestBody ShoppingCartDTO shoppingCartDTO){
        log.info("新增数据到购物车");
        cartService.addShoppingCart(shoppingCartDTO);
        return Result.success();
    }

    /**
     * 获取购物车数据
     */
    @GetMapping("/list")
    @ApiOperation(value = "获取购物车数据")
    public Result list(){
        log.info("获取购物车数据,userId={}", BaseContext.getCurrentId());
        List<ShoppingCart> shoppingCartList = cartService.showShoppingCart();
        return Result.success(shoppingCartList);
    }

    /**
     * 清空购物车数据
     */
    @DeleteMapping("/clean")
    @ApiOperation(value = "清空购物车数据")
    public Result clean(){
        log.info("清空购物车,userId={}", BaseContext.getCurrentId());
        cartService.cleanShoppingCart();
        return Result.success();
    }

    /**
     * 删除购物车数据
     */
    @PostMapping("/sub")
    @ApiOperation(value = "删除购物车数据")
    public Result delete(@RequestBody ShoppingCartDTO shoppingCartDTO){
        cartService.subShoppingCart(shoppingCartDTO);
        return Result.success();
    }
}
