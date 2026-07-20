package com.example.ordersystem.controller.customer;

import com.example.ordersystem.common.Result;
import com.example.ordersystem.dto.CreateOrderDTO;
import com.example.ordersystem.dto.OrderVO;
import com.example.ordersystem.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 顾客端 —— 下单 + 查单
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 顾客下单 */
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody CreateOrderDTO dto) {
        return Result.success(orderService.createOrder(dto));
    }

    /** 查询订单详情(顾客凭订单号查状态) */
    @GetMapping("/{orderNo}")
    public Result<OrderVO> get(@PathVariable String orderNo) {
        return Result.success(orderService.getByOrderNo(orderNo));
    }
}
