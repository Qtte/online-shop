package com.sky.service.impl;

import com.sky.entity.Advertisement;
import com.sky.mapper.AdvertisementMapper;
import com.sky.service.AdvertisementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdvertisementServiceImpl implements AdvertisementService {
    @Autowired
    AdvertisementMapper advertisementMapper;

    @Override
    public void save(Advertisement advertisement) {
        advertisementMapper.insert(advertisement);
    }

    @Override
    public List<Advertisement> list() {
        List<Advertisement> advertisementList = advertisementMapper.list();
        return advertisementList;
    }

    @Override
    public void delete(Integer id) {
        advertisementMapper.delete(id);
    }

    @Override
    public Advertisement getById(Integer id) {
        Advertisement advertisement = advertisementMapper.getById(id);
        return advertisement;
    }

    @Override
    public void update(Advertisement advertisement) {
        advertisementMapper.update(advertisement);
    }
}
