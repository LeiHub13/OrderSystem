package com.example.ordersystem.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情展示对象(顾客端 + 收银端通用)
 */
@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private String tableName;
    private Integer status;
    /** 状态中文描述,方便前端直接展示 */
    private String statusDesc;
    private BigDecimal totalAmount;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrderItemVO> items;
}
