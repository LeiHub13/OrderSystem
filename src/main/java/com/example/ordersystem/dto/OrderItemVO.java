package com.example.ordersystem.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细展示对象
 */
@Data
public class OrderItemVO {
    private Long id;
    private String dishName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
