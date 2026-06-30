package com.sky.mapper;

import com.sky.entity.Advertisement;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AdvertisementMapper {
    @Insert("insert into advertisement(image,name) values (#{image},#{name})")
    void insert(Advertisement advertisement);

    @Select("select * from advertisement")
    List<Advertisement> list();

    @Delete("delete from advertisement where id = #{id}")
    void delete(Integer id);

    @Select("select * from advertisement where id = #{id}")
    Advertisement getById(Integer id);

    @Update("update advertisement set name = #{name},image = #{image} where id = #{id} ")
    void update(Advertisement advertisement);
}
