package com.sky.controller.admin;

import com.sky.dto.GoodsDTO;
import com.sky.dto.GoodsPageQueryDTO;
import com.sky.entity.Goods;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.GoodsService;
import com.sky.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 商品管理
 */

@RestController
@RequestMapping("admin/goods")
@Api(tags = "商品相关接口")
@Slf4j
public class GoodsController {

    @Autowired
    private GoodsService GoodsService;

    @Autowired
    private RedisTemplate redisTemplate;
    /**
     * 新增商品
     * @param GoodsDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增商品操作")
    public Result save(@RequestBody GoodsDTO GoodsDTO){
        log.info("新增商品,{}",GoodsDTO);
        GoodsService.saveWithFlavor(GoodsDTO);

        //将所有的商品缓存清理掉，所有以Goods_开头的key
        String key = "Goods_" + GoodsDTO.getCategoryId();
        cleanCache(key);

        return Result.success();
    }

    /**
     * 商品分页查询
     * @param GoodsPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("商品分页查询")
    public Result<PageResult> page(GoodsPageQueryDTO GoodsPageQueryDTO){
        log.info("商品分页查询,{}",GoodsPageQueryDTO);
        PageResult pageResult = GoodsService.pageQuery(GoodsPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 商品批量删除
     */
    @DeleteMapping
    @ApiOperation(value = "商品批量删除")
    public Result delete(@RequestParam List<Long> ids){
        log.info("商品批量删除,{}",ids);
        GoodsService.deleteBatch(ids);

        //将所有的商品缓存清理掉，所有以Goods_开头的key
        cleanCache("Goods_*");

        return Result.success();
    }

    /**
     * 根据id查询商品
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据id查询商品")
    public Result<GoodsVO> getById(@PathVariable Long id){
        log.info("根据id查询商品：{}",id);
        GoodsVO goodsVO = GoodsService.getByIdWithFlavor(id);
        return Result.success(goodsVO);
    }

    /**
     * 修改商品
     * @param GoodsDTO
     * @return
     */
    @PutMapping
    @ApiOperation(value = "修改商品")
    public Result update(@RequestBody GoodsDTO GoodsDTO){
        log.info("修改商品");
        GoodsService.updateWithFlavor(GoodsDTO);

        //将所有的商品缓存清理掉，所有以Goods_开头的key
        cleanCache("Goods_*");

        return Result.success();
    }

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation(value = "根据分类id查询商品")
    public Result<List<Goods>> list(Long categoryId){
        List<Goods> Goodses = GoodsService.list(categoryId);
        return Result.success(Goodses);
    }

    /**
     * 商品启售、禁售
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "商品启售、禁售")
    public Result startOrStop(@PathVariable Integer status,Long id){

        GoodsService.startOrStop(id,status);

        //将所有的商品缓存清理掉，所有以Goods_开头的key
        cleanCache("Goods_*");

        return Result.success();
    }

    /**
     * 清理缓存数据
     * @param pattern
     */
    private void cleanCache(String pattern){
        //pattern可以时指定某一个key，也可以是带有通配符的字符串如:Goods_*
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }

}
