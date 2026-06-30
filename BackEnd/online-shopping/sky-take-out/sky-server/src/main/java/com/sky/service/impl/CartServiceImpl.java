package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Goods;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.GoodsMapper;
import com.sky.mapper.CartMapper;
import com.sky.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class CartServiceImpl implements CartService {
    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private GoodsMapper GoodsMapper;

    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        // 判断商品是否已经在购物车中
        ShoppingCart shoppingCart = new ShoppingCart();
        // 获取用户id，每个用户对应一个购物车
        Long userId = BaseContext.getCurrentId();
        Long goodsId = shoppingCartDTO.getGoodsId();
        shoppingCart.setUserId(userId);
        log.info("user_id,{}", userId);
        // 更新shoppingCart的内容，用于查询
        shoppingCart.setGoodsId(goodsId);

        // 写成list集合的型式方便以后拓展
        List<ShoppingCart> list = cartMapper.list(shoppingCart);
        // 如果商品存在，则数量加一
        if (list != null && list.size() > 0) {
            // 每次只会修改一个商品，所以直接取下标0
            ShoppingCart cart = list.get(0);

            // 购物车商品数量加一
            cart.setNumber(cart.getNumber() + 1);
            // 由于cart是从数据库查出来的，所以肯定有id(购物车的每条数据)
            cartMapper.updateNumberById(cart);
        } else {
            // 如果商品不存在，需要插入数据到购物车
            // 本次添加至购物车的是商品
            Goods Goods = GoodsMapper.getById(goodsId);
            shoppingCart.setName(Goods.getName());
            shoppingCart.setImage(Goods.getImage());
            shoppingCart.setAmount(Goods.getPrice());
            // 首次插入，数量肯定是1
            shoppingCart.setNumber(1);

            cartMapper.insert(shoppingCart);
        }

    }

    /**
     * 查询购物车数据
     * 
     * @return
     */
    @Override
    public List<ShoppingCart> showShoppingCart() {
        ShoppingCart shoppingCart = ShoppingCart.builder()
                .userId(BaseContext.getCurrentId())
                .build();
        List<ShoppingCart> list = cartMapper.list(shoppingCart);
        return list;
    }

    @Override
    public void cleanShoppingCart() {
        ShoppingCart shoppingCart = ShoppingCart.builder()
                .userId(BaseContext.getCurrentId())
                .build();
        cartMapper.delete(shoppingCart);
    }

    @Override
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {

        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> list = cartMapper.list(shoppingCart);
        // 当获取前操作的购物车数据
        ShoppingCart cart = list.get(0);
        // 如果商品数量大于一，则数量减一
        if (cart.getNumber() > 1) {
            cart.setNumber(cart.getNumber() - 1);
            cartMapper.updateNumberById(cart);
        }
        // 如果商品数量等于一，则删除购物车中该商品数据
        else {
            cartMapper.delete(cart);
        }
    }
}
