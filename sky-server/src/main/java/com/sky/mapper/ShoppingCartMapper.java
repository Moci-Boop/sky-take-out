package com.sky.mapper;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {
    void insert(ShoppingCart shoppingCart);


    @Update("UPDATE shopping_cart SET number = #{number} WHERE id = #{id}")
    void updateById(ShoppingCart shoppingCart);

    List<ShoppingCart> list(ShoppingCart shoppingCart);
}
