package com.sky.service;

import com.sky.entity.Advertisement;

import java.util.List;

public interface AdvertisementService {
    /**
     * 新增广告
     * @param advertisement
     */
    void save(Advertisement advertisement);

    /**
     * 获取广告
     */
    List<Advertisement> list();

    /**
     * 删除广告
     */
    void delete(Integer id);

    /**
     * 根据id查询广告
     * @param id
     */
    Advertisement getById(Integer id);

    /**
     * 根据id修改广告
     * @param advertisement
     */
    void update(Advertisement advertisement);
}
