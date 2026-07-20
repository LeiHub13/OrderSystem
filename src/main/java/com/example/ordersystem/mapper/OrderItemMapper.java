package com.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ordersystem.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细 Mapper —— 明细查询用 LambdaQueryWrapper(BaseMapper.selectList)
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
