package com.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ordersystem.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品分类 Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /** 顾客端:按启用状态查询,按排序值升序 */
    @Select("SELECT * FROM category WHERE status = #{status} ORDER BY sort ASC, id ASC")
    List<Category> findByStatus(@Param("status") Integer status);

    /** 管理端:全部分类,按排序值升序 */
    @Select("SELECT * FROM category ORDER BY sort ASC, id ASC")
    List<Category> findAllOrderBySort();
}
