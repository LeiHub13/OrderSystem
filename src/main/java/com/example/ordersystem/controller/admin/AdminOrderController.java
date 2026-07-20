package com.example.ordersystem.controller.admin;

import com.example.ordersystem.common.Result;
import com.example.ordersystem.dto.OrderVO;
import com.example.ordersystem.dto.UpdateStatusDTO;
import com.example.ordersystem.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收银端 —— 订单处理台
 *
 * 说明:登录鉴权后续再补(加 Spring Security + JWT),当前先跑通核心流程
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor  //无需手写构造函数引入Beans
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 查询订单列表
     * @param status 订单状态码;不传则返回活跃订单(待接单/制作中/已上菜)
     */
    @GetMapping
    public Result<List<OrderVO>> list(@RequestParam(required = false) Integer status) {
        return Result.success(orderService.listByStatus(status));
    }

    /** 修改订单状态(接单/制作中/上菜/完成/取消) */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateStatusDTO dto) {
        orderService.updateStatus(id, dto);
        return Result.success();
    }
}
