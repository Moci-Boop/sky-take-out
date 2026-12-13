package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    @AutoFill(OperationType.INSERT)
    void save(Dish dish);

    Page<DishVO> page(DishPageQueryDTO dishPageQueryDTO);


    Integer selectStatusByIds(List<Long> ids);

    void deleteBatch(List<Long> ids);

    DishVO selectById(Long id);

    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);


    @Select("select * from dish where category_id = #{categoryId} and status = #{status}")
    List<Dish> selectByCategoryId(Dish dish);

    List<Dish> selectBySetemalId(Long id);
}
