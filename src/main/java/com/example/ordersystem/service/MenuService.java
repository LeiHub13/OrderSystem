package com.example.ordersystem.service;

import com.example.ordersystem.dto.DishVO;
import com.example.ordersystem.dto.MenuVO;
import com.example.ordersystem.entity.Category;
import com.example.ordersystem.entity.Dish;
import com.example.ordersystem.mapper.CategoryMapper;
import com.example.ordersystem.mapper.DishMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单服务 —— 顾客端菜单查询
 */
@Service
@RequiredArgsConstructor
public class MenuService {

    private final CategoryMapper categoryMapper;
    private final DishMapper dishMapper;

    /**
     * 获取完整菜单:启用的分类 + 每个分类下上架的菜品
     */
    public List<MenuVO> getMenu() {
        List<Category> categories = categoryMapper.findByStatus(1);
        List<MenuVO> result = new ArrayList<>();
        for (Category cat : categories) {
            List<Dish> dishes = dishMapper.findOnSaleByCategory(cat.getId());

            MenuVO vo = new MenuVO();
            vo.setCategoryId(cat.getId());
            vo.setCategoryName(cat.getName());
            vo.setDishes(dishes.stream().map(this::toDishVO).toList());
            result.add(vo);
        }
        return result;
    }

    private DishVO toDishVO(Dish dish) {
        DishVO vo = new DishVO();
        vo.setId(dish.getId());
        vo.setName(dish.getName());
        vo.setPrice(dish.getPrice());
        vo.setImage(dish.getImage());
        vo.setDescription(dish.getDescription());
        return vo;
    }
}
