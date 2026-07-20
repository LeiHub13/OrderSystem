package com.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单主表 —— 类名 Order,表名 orders(避开 SQL 保留字)
 */
@Data
@TableName("orders")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务订单号,展示给顾客/收银员 */
    private String orderNo;

    private Long tableId;

    /** 桌号快照,下单时记录 */
    private String tableName;

    /** 订单状态,见 OrderStatus 枚举 */
    private Integer status;

    /** 订单总金额,后端重算,不信任前端 */
    private BigDecimal totalAmount;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
