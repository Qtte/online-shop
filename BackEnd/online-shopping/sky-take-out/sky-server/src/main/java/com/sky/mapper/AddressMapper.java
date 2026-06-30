package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AddressMapper {

    /**
     * 条件查询
     * @param addressBook
     * @return
     */
    List<AddressBook> list(AddressBook addressBook);

    /**
     * 新增
     * @param addressBook
     */
    @Insert("insert into address" +
            "        (user_id, consignee, phone, province_name, city_name," +
            "         district_name, detail)" +
            "        values (#{userId}, #{consignee}, #{phone}, #{provinceName}, #{cityName}," +
            "                #{districtName}, #{detail})")
    void insert(AddressBook addressBook);

    /**
     * 根据id查询
     * @param id
     * @return
     */
    @Select("select * from address where id = #{id}")
    AddressBook getById(Long id);

    @Select("select * from address where id = #{id} and user_id = #{userId}")
    AddressBook getByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 根据id修改
     * @param addressBook
     */
    void update(AddressBook addressBook);

    void updateByIdAndUserId(AddressBook addressBook);

    /**
     * 根据id删除地址
     * @param id
     */
    @Delete("delete from address where id = #{id}")
    void deleteById(Long id);

    @Delete("delete from address where id = #{id} and user_id = #{userId}")
    void deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

}
