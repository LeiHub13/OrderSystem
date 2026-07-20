package com.example.ordersystem.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品展示对象(返回给顾客端)
 */
@Data
public class DishVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private String image;
    private String description;
}
