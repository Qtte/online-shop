package com.sky.service;

import com.sky.entity.Goods;
import com.sky.mapper.GoodsMapper;
import com.sky.vo.GoodsVO;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class GoodsCacheService {

    private static final String GOODS_CACHE_KEY_PREFIX = "goods:";
    private static final String GOODS_LIST_CACHE_KEY_PREFIX = "goods:list:";
    private static final String GOODS_LOCK_KEY_PREFIX = "goods:lock:";

    private static final long GOODS_TTL_MINUTES = 30;
    private static final long LOCK_WAIT_TIME_SECONDS = 5;
    private static final long LOCK_LEASE_TIME_SECONDS = 10;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private GoodsMapper goodsMapper;

    public GoodsVO getGoodsById(Long goodsId) {
        String cacheKey = GOODS_CACHE_KEY_PREFIX + goodsId;

        GoodsVO cachedGoods = (GoodsVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedGoods != null) {
            log.info("缓存命中，商品ID: {}", goodsId);
            return cachedGoods;
        }

        log.info("缓存未命中，查询数据库并加锁保护，商品ID: {}", goodsId);
        return loadGoodsWithLock(goodsId, cacheKey);
    }

    private GoodsVO loadGoodsWithLock(Long goodsId, String cacheKey) {
        String lockKey = GOODS_LOCK_KEY_PREFIX + goodsId;
        RLock lock = redissonClient.getFairLock(lockKey);

        try {
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME_SECONDS, LOCK_LEASE_TIME_SECONDS, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("获取商品缓存锁失败，商品ID: {}", goodsId);
                return getGoodsFromDB(goodsId);
            }

            try {
                GoodsVO cachedGoods = (GoodsVO) redisTemplate.opsForValue().get(cacheKey);
                if (cachedGoods != null) {
                    log.info("双重检查缓存命中，商品ID: {}", goodsId);
                    return cachedGoods;
                }

                GoodsVO goodsVO = getGoodsFromDB(goodsId);
                if (goodsVO != null) {
                    redisTemplate.opsForValue().set(cacheKey, goodsVO, GOODS_TTL_MINUTES, TimeUnit.MINUTES);
                    log.info("商品缓存已设置，商品ID: {}, TTL: {}分钟", goodsId, GOODS_TTL_MINUTES);
                }

                return goodsVO;

            } finally {
                lock.unlock();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取商品缓存锁被中断", e);
            return getGoodsFromDB(goodsId);
        }
    }

    public List<Goods> getGoodsByCategoryId(Long categoryId) {
        String cacheKey = GOODS_LIST_CACHE_KEY_PREFIX + categoryId;

        List<Goods> cachedList = (List<Goods>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedList != null && !cachedList.isEmpty()) {
            log.info("商品列表缓存命中，分类ID: {}", categoryId);
            return cachedList;
        }

        log.info("商品列表缓存未命中，查询数据库，分类ID: {}", categoryId);
        List<Goods> goodsList = goodsMapper.getByCategoryId(categoryId);

        if (goodsList != null && !goodsList.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, goodsList, GOODS_TTL_MINUTES, TimeUnit.MINUTES);
            log.info("商品列表缓存已设置，分类ID: {}, 数量: {}", categoryId, goodsList.size());
        }

        return goodsList;
    }

    public void evictGoodsCache(Long goodsId) {
        String cacheKey = GOODS_CACHE_KEY_PREFIX + goodsId;
        redisTemplate.delete(cacheKey);
        log.info("清除商品缓存，商品ID: {}", goodsId);
    }

    public void evictGoodsListCache(Long categoryId) {
        String cacheKey = GOODS_LIST_CACHE_KEY_PREFIX + categoryId;
        redisTemplate.delete(cacheKey);
        log.info("清除商品列表缓存，分类ID: {}", categoryId);
    }

    private GoodsVO getGoodsFromDB(Long goodsId) {
        Goods goods = goodsMapper.getById(goodsId);
        if (goods == null) {
            return null;
        }

        GoodsVO goodsVO = new GoodsVO();
        BeanUtils.copyProperties(goods, goodsVO);
        return goodsVO;
    }
}
