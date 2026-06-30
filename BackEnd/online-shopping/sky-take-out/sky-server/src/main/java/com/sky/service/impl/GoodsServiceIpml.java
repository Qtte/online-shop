package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.GoodsDTO;
import com.sky.dto.GoodsPageQueryDTO;
import com.sky.entity.Goods;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.GoodsMapper;
import com.sky.result.PageResult;
import com.sky.service.GoodsService;
import com.sky.service.RedisStockService;
import com.sky.vo.GoodsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class GoodsServiceIpml implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisStockService redisStockService;
    /**
     * 新增商品和相应的口味
     * @param GoodsDTO
     */
    @Override
    @Transactional  // 开始事务，保证操作的原子性，需要在启动类开启事务管理
    public void saveWithFlavor(GoodsDTO GoodsDTO) {
        Goods Goods = new Goods();  //Goods中没有口味表
        //属性拷贝
        BeanUtils.copyProperties(GoodsDTO,Goods);
        //向商品表插入1条数据
        goodsMapper.insert(Goods);

        //获取insert语句生成的主键值
        Long id = Goods.getId();
        redisStockService.syncStockToRedis(id);
    }

    /**
     * 茶品分页查询
     *
     * @param GoodsPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(GoodsPageQueryDTO GoodsPageQueryDTO) {
        PageHelper.startPage(GoodsPageQueryDTO.getPage(),GoodsPageQueryDTO.getPageSize());
        Page<GoodsVO> page = goodsMapper.pageQuery(GoodsPageQueryDTO);
        System.out.println(page.getResult());

        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void deleteBatch(@RequestParam List<Long> ids) {
        //判断当前商品是否能够删除---是否存在起售中的商品？？
        for (Long id : ids) {
            Goods Goods = goodsMapper.getById(id);
            if(Goods.getStatus() == StatusConstant.ENABLE){
                //当前商品处于起售中，不能删除
                throw new DeletionNotAllowedException(MessageConstant.Goods_ON_SALE);
            }
        }


        //根据id集合批量删除商品表中的商品数据
        goodsMapper.deleteByIds(ids);
        for (Long id : ids) {
            redisStockService.evictStock(id);
        }
    }

    @Override
    public GoodsVO getByIdWithFlavor(Long id) {
        //根据id查询商品数据
        Goods Goods = goodsMapper.getById(id);

        //将查询到的数据封装到VO
        GoodsVO goodsVO = new GoodsVO();
        BeanUtils.copyProperties(Goods, goodsVO);

        return goodsVO;
    }

    @Override
    public void updateWithFlavor(GoodsDTO GoodsDTO) {
        //修改商品表基本信息
        Goods Goods = new Goods();
        BeanUtils.copyProperties(GoodsDTO,Goods);
        goodsMapper.update(Goods);
        redisStockService.syncStockToRedis(Goods.getId());
    }

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    @Override
    public List<Goods> list(Long categoryId) {
        List<Goods> Goodses = goodsMapper.getByCategoryId(categoryId);
        return Goodses;
    }

    /**
     *商品启售、禁售
     * @param id
     * @param status
     */
    @Override
    public void startOrStop(Long id,Integer status) {
        Goods Goods = new Goods();
        Goods.setStatus(status);
        Goods.setId(id);
        goodsMapper.update(Goods);
        redisStockService.syncStockToRedis(id);
    }

    /**
     * 条件查询商品和口味
     * @param Goods
     * @return
     */
    public List<GoodsVO> listWithFlavor(Goods Goods) {
        //检索商品
        List<Goods> GoodsList = goodsMapper.list(Goods);

        List<GoodsVO> goodsVOList = new ArrayList<>();

        for (Goods d : GoodsList) {
            GoodsVO goodsVO = new GoodsVO();
            BeanUtils.copyProperties(d, goodsVO);
            goodsVOList.add(goodsVO);
        }

        return goodsVOList;
    }
}
