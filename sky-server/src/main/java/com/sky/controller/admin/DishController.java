package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Api(tags = "菜品接口")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    //新增菜品
    @ApiOperation("新增菜品")
    @PostMapping
    public Result save(@RequestBody DishDTO dishDTO){
        String key = "dish_" + dishDTO.getCategoryId();
        deleteCache(key);

        dishService.save(dishDTO);
        return Result.success();
    }

    //分页查询菜品列表
    @ApiOperation("分页查询菜品列表")
    @GetMapping("/page")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO){
        PageResult pageResult = dishService.page(dishPageQueryDTO);
        return Result.success(pageResult);

    }

    //批量删除菜品
    @DeleteMapping
    @ApiOperation("批量删除菜品")
    public Result delete(@RequestParam List<Long> ids){
        String pattern = "dish_*";
        deleteCache(pattern);

        log.info("删除菜品，ids={}",ids);
        dishService.delete(ids);
        return Result.success();
    }

    //根据id查询菜品详情
    @ApiOperation("根据id查询菜品详情")
    @GetMapping("/{id}")
    public Result<DishVO> detail(@PathVariable Long id){
        DishVO dishVO = dishService.detail(id);
        return Result.success(dishVO);
    }

    //修改菜品
    @ApiOperation("修改菜品")
    @PutMapping
    public Result update(@RequestBody DishDTO dishDTO){
        String pattern = "dish_*";
        deleteCache(pattern);

        dishService.update(dishDTO);
        return Result.success();
    }

    //菜品起售停售
    @ApiOperation("菜品起售停售")
    @PostMapping("/status/{status}")
    public Result status(@PathVariable Integer status,@RequestParam Long id){
        String pattern = "dish_*";
        deleteCache(pattern);

        dishService.status(status,id);
        return Result.success();
    }

    //根据分类id查询菜品
    @ApiOperation("根据分类id查询菜品")
    @GetMapping("/list")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }

    //定义删除缓存方法
    private void deleteCache(String pattern){
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }
}
