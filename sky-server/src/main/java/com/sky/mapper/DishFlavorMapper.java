package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {


    void saveBatch(List<DishFlavor> flavors);

    void deleteBatch(List<Long> ids);

    List<DishFlavor> selectByDishId(Long id);

    void update(List<DishFlavor> flavors);

    @Select("select id from dish_flavor where dish_id = #{dishId}")
    List<Long> selectIdsByDishId(Long dishId);

    @Delete("delete from dish_flavor where dish_id = #{dishId}")
    void deleteByDishId(Long id);
}
