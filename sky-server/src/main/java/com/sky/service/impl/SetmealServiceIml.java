package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SetmealServiceIml implements SetmealService {
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private DishMapper dishMapper;


    @Override
    @Transactional
    public void save(SetmealDTO setmealDTO) {
        //新增套餐
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        //默认状态为禁用
        setmeal.setStatus(StatusConstant.DISABLE);
        setmealMapper.save(setmeal);
        //新增套餐菜品关系
        Long id = setmeal.getId();
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && setmealDishes.size() > 0) {
            setmealDishes.forEach(
                    setmealDish ->
                            setmealDish.setSetmealId(id)
            );
            setmealDishMapper.insertBatch(setmealDishes);
        }

    }

    @Override
    public PageResult page(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        Page<SetmealVO> page = setmealMapper.page(setmealPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public SetmealVO getById(Long id) {
        Setmeal setmeal = setmealMapper.getById(id);
        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal,setmealVO);
        //查询套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDishMapper.selectBySetmealId(id);
        setmealVO.setSetmealDishes(setmealDishes);
        return setmealVO;
    }

    @Override
    @Transactional
    public void updateWithSetmealDish(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        //更新套餐列表
        BeanUtils.copyProperties(setmealDTO,setmeal);
        setmealMapper.update(setmeal);
        //更新套餐关系菜品
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if(setmealDishes == null || setmealDishes.size() == 0){
            return;
        }
            //删除旧的套餐关系菜品
            setmealDishMapper.deleteBySetmealId(setmeal.getId());
            setmealDishes.forEach(
                    setmealDish ->{
                        setmealDish.setSetmealId(setmeal.getId());
                    }
            );
            setmealDishMapper.insertBatch(setmealDishes);

    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //判断套餐状态
        java.lang.Integer count = setmealMapper.countByIds(ids);
        if (count > 0) {
            throw new DeletionNotAllowedException("在售状态下，不可删除套餐");
        }
        //删除套餐菜品关系
        ids.forEach(
                id ->{
                    setmealDishMapper.deleteBySetmealId(id);
                }
        );
        //删除套餐
        setmealMapper.deleteBatch(ids);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if(status == StatusConstant.ENABLE){
            List<Dish> dishes = dishMapper.selectBySetemalId(id);
            if (dishes != null && dishes.size() > 0) {
                dishes.forEach(
                        dish ->{
                            if(dish.getStatus() == StatusConstant.DISABLE){
                                throw new SetmealEnableFailedException("套餐内包含未启售菜品，无法启售");
                            }
                        }
                );
            }
        }
        //更新套餐状态
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status)
                .build();
        setmealMapper.update(setmeal);
    }

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> list = setmealMapper.list(setmeal);
        return list;
    }

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    public List<DishItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
