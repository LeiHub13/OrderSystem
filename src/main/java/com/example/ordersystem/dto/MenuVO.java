package com.example.ordersystem.dto;

import lombok.Data;

import java.util.List;

/**
 * 菜单展示对象:一个分类 + 该分类下的菜品
 */
@Data
public class MenuVO {
    private Long categoryId;
    private String categoryName;
    private List<DishVO> dishes;
}
