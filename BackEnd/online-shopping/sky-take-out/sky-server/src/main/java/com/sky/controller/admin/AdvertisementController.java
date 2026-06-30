package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.entity.Advertisement;
import com.sky.result.Result;
import com.sky.service.AdvertisementService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 广告管理
 */
@RestController
@RequestMapping("/admin/advertisement")
@Slf4j
public class AdvertisementController {
    @Autowired
    AdvertisementService advertisementService;

    /**
     * 新增广告
     */
    @PostMapping
    @ApiOperation("新增广告")
    public Result<String> save(@RequestBody Advertisement advertisement){
        log.info("新增广告：{}", advertisement);
        advertisementService.save(advertisement);
        return Result.success();
    }

    /**
     * 获取广告
     */
    @GetMapping
    @ApiOperation("获取广告")
    public Result<List<Advertisement>> list(){
        log.info("获取广告");
        List<Advertisement> advertisementList = advertisementService.list();
        return Result.success(advertisementList);
    }

    /**
     * 删除广告
     */
    @DeleteMapping
    @ApiOperation("删除广告")
    public Result<String> delete(Integer id){
        log.info("删除广告,{}",id);
        advertisementService.delete(id);
        return Result.success();
    }

    /**
     * 根据id修改广告
     */
    @PutMapping
    @ApiOperation("根据id修改广告")
    public Result<String> update(@RequestBody Advertisement advertisement){
        log.info("根据id修改广告,{}",advertisement);
        advertisementService.update(advertisement);
        return Result.success();
    }

    /**
     * 根据id来查询广告
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询广告")
    public Result<Advertisement> getById(@PathVariable Integer id){
        log.info("根据id查询广告,{}",id);
        Advertisement advertisement = advertisementService.getById(id);
        return Result.success(advertisement);
    }
}
