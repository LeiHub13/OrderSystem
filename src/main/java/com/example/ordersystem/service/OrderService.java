package com.example.ordersystem.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ordersystem.common.BusinessException;
import com.example.ordersystem.common.ResultCode;
import com.example.ordersystem.dto.CreateOrderDTO;
import com.example.ordersystem.dto.OrderItemDTO;
import com.example.ordersystem.dto.OrderItemVO;
import com.example.ordersystem.dto.OrderVO;
import com.example.ordersystem.dto.UpdateStatusDTO;
import com.example.ordersystem.entity.DiningTable;
import com.example.ordersystem.entity.Dish;
import com.example.ordersystem.entity.Order;
import com.example.ordersystem.entity.OrderItem;
import com.example.ordersystem.enums.OrderStatus;
import com.example.ordersystem.mapper.DiningTableMapper;
import com.example.ordersystem.mapper.DishMapper;
import com.example.ordersystem.mapper.OrderItemMapper;
import com.example.ordersystem.mapper.OrderMapper;
import com.example.ordersystem.websocket.OrderWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单服务 —— 下单、查单、状态变更(状态机核心)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final DiningTableMapper diningTableMapper;
    private final OrderWebSocketHandler webSocketHandler;

    /**
     * 顾客下单 —— 核心流程:
     * 1. 校验桌台存在
     * 2. 批量查菜品,校验存在且上架
     * 3. 后端重算金额(不信前端)
     * 4. 保存订单主表 + 明细(事务)
     * 5. 推送新单到收银端
     */
    @Transactional
    public OrderVO createOrder(CreateOrderDTO dto) {
        // 1. 校验桌台
        DiningTable table = diningTableMapper.selectById(dto.getTableId());
        if (table == null) {
            throw new BusinessException(ResultCode.TABLE_NOT_FOUND);
        }

        // 2. 批量查菜品,建索引
        List<Long> dishIds = dto.getItems().stream().map(OrderItemDTO::getDishId).toList();
        List<Dish> dishes = dishMapper.selectBatchIds(dishIds);
        Map<Long, Dish> dishMap = dishes.stream()
                .collect(Collectors.toMap(Dish::getId, Function.identity()));

        // 3. 构建明细 + 后端重算金额
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemDTO itemDTO : dto.getItems()) {
            Dish dish = dishMap.get(itemDTO.getDishId());
            if (dish == null || dish.getStatus() == null || dish.getStatus() != 1) {
                throw new BusinessException(ResultCode.DISH_NOT_FOUND,
                        "菜品不存在或已下架: " + itemDTO.getDishId());
            }
            int qty = itemDTO.getQuantity();
            BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(qty));
            total = total.add(subtotal);

            OrderItem item = new OrderItem();
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());   // 快照
            item.setPrice(dish.getPrice());     // 快照
            item.setQuantity(qty);
            item.setSubtotal(subtotal);
            items.add(item);
        }

        // 4. 生成订单号,保存主表(MP insert 后主键回填到 order.id),再保存明细
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTableId(table.getId());
        order.setTableName(table.getName());    // 快照
        order.setStatus(OrderStatus.PENDING.getCode());
        order.setTotalAmount(total);
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);              // 主键回填

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        OrderVO vo = toOrderVO(order, items);

        // 5. 推送新单到收银端
        try {
            webSocketHandler.broadcast(Map.of(
                    "type", "NEW_ORDER",
                    "data", vo
            ));
        } catch (Exception e) {
            log.warn("新单推送失败,不影响下单: {}", e.getMessage());
        }

        log.info("下单成功 orderNo={}, table={}, total={}", order.getOrderNo(), table.getName(), total);
        return vo;
    }

    /**
     * 顾客查订单详情
     */
    public OrderVO getByOrderNo(String orderNo) {
        Order order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId())
                        .orderByAsc(OrderItem::getId));
        return toOrderVO(order, items);
    }

    /**
     * 收银端:按状态查订单列表(带明细)
     */
    public List<OrderVO> listByStatus(Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        } else {
            // 查活跃订单
            wrapper.in(Order::getStatus, OrderStatus.activeCodes());
        }
        wrapper.orderByDesc(Order::getCreateTime);
        List<Order> orders = orderMapper.selectList(wrapper);

        if (orders.isEmpty()) {
            return List.of();
        }
        // 一次性查明细,按 orderId 分组
        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> allItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds)
                        .orderByAsc(OrderItem::getOrderId)
                        .orderByAsc(OrderItem::getId));
        Map<Long, List<OrderItem>> itemMap = allItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        return orders.stream()
                .map(o -> toOrderVO(o, itemMap.getOrDefault(o.getId(), List.of())))
                .toList();
    }

    /**
     * 状态变更 —— 状态机核心,带条件更新防并发
     */
    @Transactional
    public void updateStatus(Long orderId, UpdateStatusDTO dto) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        OrderStatus from = OrderStatus.of(order.getStatus());
        OrderStatus to = OrderStatus.of(dto.getStatus());
        if (from == null || to == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "非法状态值");
        }
        if (!OrderStatus.canTransit(from, to)) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID,
                    "不允许从「" + from.getDesc() + "」变更为「" + to.getDesc() + "」");
        }

        // 带条件更新:WHERE id=? AND status=from,并发安全
        int affected = orderMapper.updateStatusIfMatch(orderId, from.getCode(), to.getCode());
        if (affected == 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID,
                    "订单状态已被其他操作改变,请刷新后重试");
        }

        // 推送状态变更到收银端
        try {
            webSocketHandler.broadcast(Map.of(
                    "type", "STATUS_CHANGE",
                    "data", Map.of(
                            "orderId", orderId,
                            "from", from.getCode(),
                            "to", to.getCode(),
                            "toDesc", to.getDesc()
                    )
            ));
        } catch (Exception e) {
            log.warn("状态变更推送失败: {}", e.getMessage());
        }

        log.info("订单状态变更 orderId: {} -> {}", from.getDesc(), to.getDesc());
    }

    // ---------- 工具方法 ----------

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private OrderVO toOrderVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTableName(order.getTableName());
        vo.setStatus(order.getStatus());
        OrderStatus status = OrderStatus.of(order.getStatus());
        vo.setStatusDesc(status != null ? status.getDesc() : "未知");
        vo.setTotalAmount(order.getTotalAmount());
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());
        vo.setItems(items.stream().map(this::toOrderItemVO).toList());
        return vo;
    }

    private OrderItemVO toOrderItemVO(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setId(item.getId());
        vo.setDishName(item.getDishName());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        vo.setSubtotal(item.getSubtotal());
        return vo;
    }
}
