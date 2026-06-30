package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.GoodsPageQueryDTO;
import com.sky.entity.Goods;
import com.sky.enumeration.OperationType;
import com.sky.vo.GoodsVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GoodsMapper {

    @Select("select count(id) from goods where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    @AutoFill(value = OperationType.INSERT)
    void insert(Goods goods);

    Page<GoodsVO> pageQuery(GoodsPageQueryDTO goodsPageQueryDTO);

    @Select("select * from goods where id = #{id}")
    Goods getById(Long id);

    @Delete("delete from goods where id = #{id}")
    void deleteById(Long id);

    void deleteByIds(List<Long> ids);

    @AutoFill(OperationType.UPDATE)
    void update(Goods goods);

    @Select("select * from goods where category_id = #{categoryId}")
    List<Goods> getByCategoryId(Long categoryId);

    List<Goods> list(Goods goods);

    @Update("update goods " +
            "set stock = stock - #{quantity}, version = version + 1 " +
            "where id = #{goodsId} and stock >= #{quantity}")
    int deductStock(@Param("goodsId") Long goodsId,
                    @Param("quantity") Integer quantity);

    @Select("select stock from goods where id = #{goodsId}")
    Integer getStockByGoodsId(@Param("goodsId") Long goodsId);

    @Update("update goods set stock = stock + #{quantity}, version = version + 1 where id = #{goodsId}")
    void restoreStock(@Param("goodsId") Long goodsId, @Param("quantity") Integer quantity);
}
