package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        //获取用户id
        Long userId = BaseContext.getCurrentId();
        //判断购物车是否存在该菜品或套餐
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);

        if(list != null && list.size() > 0){
            //如果存在，更新数量
            ShoppingCart cart = list.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateById(cart);
            return;
        }

        //准备数据
        DishVO dishVO = dishMapper.selectById(shoppingCartDTO.getDishId());
        Setmeal setmeal = setmealMapper.getById(shoppingCartDTO.getSetmealId());
        //创建购物车对象
        shoppingCart.setName(dishVO != null ? dishVO.getName() : setmeal.getName());
        shoppingCart.setNumber(1);
        shoppingCart.setAmount(dishVO != null ? dishVO.getPrice() : setmeal.getPrice());
        shoppingCart.setImage(dishVO != null ? dishVO.getImage() : setmeal.getImage());
        shoppingCartMapper.insert(shoppingCart);



    }

    @Override
    public List<ShoppingCart> list() {
        //获取用户id
        Long userId = BaseContext.getCurrentId();
        //查询购物车
        ShoppingCart shoppingCart = ShoppingCart.builder()
                .userId(userId)
                .build();
        return shoppingCartMapper.list(shoppingCart);
    }

    @Override
    public void deleteAll() {
        //获取用户id
        Long userId = BaseContext.getCurrentId();
        //删除购物车

        shoppingCartMapper.delete(userId);
    }

    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        //获取用户id
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(userId);

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        ShoppingCart cart = list.get(0);
        cart.setNumber(cart.getNumber() - 1);

        shoppingCartMapper.sub(cart);

        if(cart.getNumber() <= 0){
            //如果数量为0，删除购物车
            shoppingCartMapper.deleteById(cart.getId());
        }
    }
}
