package com.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 桌台
 */
@Data
@TableName("dining_table")
public class DiningTable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 桌号名称,如"大堂1号" */
    private String name;

    /** 座位数 */
    private Integer seats;

    /** 1=空闲 2=使用中 3=待清理 */
    private Integer status;

    private LocalDateTime createTime;
}
