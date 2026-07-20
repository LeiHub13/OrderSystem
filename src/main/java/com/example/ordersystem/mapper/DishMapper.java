package com.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ordersystem.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品 Mapper
 * <p>
 * 批量按 id 查询用 BaseMapper.selectBatchIds(Collection),不再单独定义 findByIdIn。
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    /** 顾客端:按分类查上架菜品 */
    @Select("SELECT * FROM dish WHERE category_id = #{categoryId} AND status = 1 ORDER BY id ASC")
    List<Dish> findOnSaleByCategory(@Param("categoryId") Long categoryId);

    /** 管理端:全部菜品 */
    @Select("SELECT * FROM dish ORDER BY category_id ASC, id ASC")
    List<Dish> findAllOrderById();
}
