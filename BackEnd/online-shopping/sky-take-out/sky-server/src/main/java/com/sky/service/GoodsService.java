package com.sky.service;

import com.sky.dto.GoodsDTO;
import com.sky.dto.GoodsPageQueryDTO;
import com.sky.entity.Goods;
import com.sky.result.PageResult;
import com.sky.vo.GoodsVO;

import java.util.List;

public interface GoodsService {
    /**
     * 新增商品和对应的口味数据
     * @param GoodsDTO
     */
    public void saveWithFlavor(GoodsDTO GoodsDTO);

    /**
     * 商品分页查询
     *
     * @param GoodsPageQueryDTO
     * @return
     */
    PageResult pageQuery(GoodsPageQueryDTO GoodsPageQueryDTO);

    /**
     * 商品批量删除
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据id查询商品
     * @return
     */
    GoodsVO getByIdWithFlavor(Long id);

    /**
     * 根据id修改商品基本信息和口味信息
     * @param GoodsDTO
     */
    void updateWithFlavor(GoodsDTO GoodsDTO);

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    List<Goods> list(Long categoryId);

    /**
     * 商品启售、禁售
     * @param id
     * @param status
     */
    void startOrStop(Long id, Integer status);

    /**
     * 条件查询商品和口味
     * @param Goods
     * @return
     */
    List<GoodsVO> listWithFlavor(Goods Goods);
}
