package com.sky.controller.user;

import com.sky.entity.Advertisement;
import com.sky.result.Result;
import com.sky.service.AdvertisementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 广告管理
 */
@RestController("userAdvertisementController")
@RequestMapping("/user/advertisement")
@Api(tags = "C端-广告接口")
@Slf4j
public class AdvertisementController {
    @Autowired
    AdvertisementService advertisementService;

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
}
