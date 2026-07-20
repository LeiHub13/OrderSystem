package com.example.ordersystem.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收银端修改订单状态请求
 */
@Data
public class UpdateStatusDTO {

    @NotNull(message = "目标状态不能为空")
    private Integer status;
}
