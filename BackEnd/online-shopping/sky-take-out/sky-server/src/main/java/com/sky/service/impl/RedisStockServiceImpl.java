package com.sky.service.impl;

import com.sky.mapper.GoodsMapper;
import com.sky.service.RedisStockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
@Service
public class RedisStockServiceImpl implements RedisStockService {

    private static final String GOODS_STOCK_KEY_PREFIX = "goods:stock:";

    private final DefaultRedisScript<Long> preDeductScript = new DefaultRedisScript<>();

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private GoodsMapper goodsMapper;

    public RedisStockServiceImpl() {
        preDeductScript.setLocation(new ClassPathResource("lua/pre_deduct_stock.lua"));
        preDeductScript.setResultType(Long.class);
    }

    @Override
    public boolean preDeduct(Long goodsId, Integer quantity) {
        // 如果找不到该商品，先初始化库存
        initStockIfAbsent(goodsId);
        // 执行预扣库存
        Long result = stringRedisTemplate.execute(
                preDeductScript,
                Collections.singletonList(buildStockKey(goodsId)),
                String.valueOf(quantity)
        );

        if (result == null) {
            log.warn("Redis 预扣库存返回空结果, goodsId={}, quantity={}", goodsId, quantity);
            return false;
        }

        // 有可能因为并发竞争导致key给别的线程删除了，则重新从DB同步一次
        if (result == -1L) {
            // 从数据库重新查库存，强制写入 Redis
            syncStockToRedis(goodsId);
            result = stringRedisTemplate.execute(
                    preDeductScript,
                    Collections.singletonList(buildStockKey(goodsId)),
                    String.valueOf(quantity)
            );
        }

        return Long.valueOf(1L).equals(result);
    }

    @Override
    public void rollbackDeduct(Long goodsId, Integer quantity) {
        String stockKey = buildStockKey(goodsId);
        Boolean hasKey = stringRedisTemplate.hasKey(stockKey);
        // Key 里有值，直接恢复即可
        if (Boolean.TRUE.equals(hasKey)) {
            stringRedisTemplate.opsForValue().increment(stockKey, quantity.longValue());
            return;
        }

        // Key 不存在，从 DB 全量同步更可靠
        syncStockToRedis(goodsId);
    }

    @Override
    public void syncStockToRedis(Long goodsId) {
        Integer stock = goodsMapper.getStockByGoodsId(goodsId);
        String stockKey = buildStockKey(goodsId);
        if (stock == null) {
            stringRedisTemplate.delete(stockKey);
            return;
        }

        stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(stock));
    }

    @Override
    public void evictStock(Long goodsId) {
        stringRedisTemplate.delete(buildStockKey(goodsId));
    }

    // // 在 preDeduct 前调用，如果 key 不存在，从 DB 查询库存并写入
    private void initStockIfAbsent(Long goodsId) {
        String stockKey = buildStockKey(goodsId);
        Boolean hasKey = stringRedisTemplate.hasKey(stockKey);
        if (Boolean.TRUE.equals(hasKey)) {
            return;
        }

        Integer stock = goodsMapper.getStockByGoodsId(goodsId);
        if (stock == null) {
            return;
        }

        stringRedisTemplate.opsForValue().setIfAbsent(stockKey, String.valueOf(stock));
    }

    private String buildStockKey(Long goodsId) {
        return GOODS_STOCK_KEY_PREFIX + goodsId;
    }
}
