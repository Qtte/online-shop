package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Goods;
import com.sky.result.Result;
import com.sky.service.GoodsService;
import com.sky.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userGoodsController")
@RequestMapping("/user/goods")
@Slf4j
@Api(tags = "C端-商品浏览接口")
public class GoodsController {
    @Autowired
    private GoodsService GoodsService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询商品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询商品")
    public Result<List<GoodsVO>> list(Long categoryId) {
        //构建redis中的key，规则：Goods_分类id
        String key = "Goods_" + categoryId;
        //查询redis中是否存在商品数据
        List<GoodsVO> list = (List<GoodsVO>) redisTemplate.opsForValue().get(key);
        //如果存在，直接返回，无须查询数据库
        if(list != null && list.size() > 0){
            return Result.success(list);
        }

        Goods Goods = new Goods();
        Goods.setCategoryId(categoryId);
        Goods.setStatus(StatusConstant.ENABLE);//查询起售中的商品

        //如果不存在，查询数据库，将查询到的数据放到redis中
        list = GoodsService.listWithFlavor(Goods);
        redisTemplate.opsForValue().set(key,list);

        return Result.success(list);
    }

}
