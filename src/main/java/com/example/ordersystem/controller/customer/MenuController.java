package com.example.ordersystem.controller.customer;

import com.example.ordersystem.common.Result;
import com.example.ordersystem.dto.MenuVO;
import com.example.ordersystem.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 顾客端 —— 菜单接口
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /** 获取完整菜单(分类 + 菜品) */
    @GetMapping("/menu")
    public Result<List<MenuVO>> menu() {
        return Result.success(menuService.getMenu());
    }
}
