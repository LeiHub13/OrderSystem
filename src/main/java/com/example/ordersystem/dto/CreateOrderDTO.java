package com.example.ordersystem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 顾客下单请求
 */
@Data
public class CreateOrderDTO {

    @NotNull(message = "桌台ID不能为空")
    private Long tableId;

    @NotEmpty(message = "购物车不能为空")
    @Valid
    private List<OrderItemDTO> items;

    /** 备注,可选 */
    private String remark;
}
