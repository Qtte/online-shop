package com.sky.service;

public interface RedisStockService {

    boolean preDeduct(Long goodsId, Integer quantity);

    void rollbackDeduct(Long goodsId, Integer quantity);

    void syncStockToRedis(Long goodsId);

    void evictStock(Long goodsId);
}
