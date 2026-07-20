package com.example.ordersystem.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 订单状态枚举 —— 状态机的核心,所有状态变更必须经过合法校验
 *
 * 状态流转:
 *   待接单(PENDING) -> 制作中(COOKING) -> 已上菜(SERVED) -> 已完成(FINISHED)
 *   待接单(PENDING) -> 已取消(CANCELED)
 */
@Getter
public enum OrderStatus {

    PENDING(1, "待接单"),
    COOKING(2, "制作中"),
    SERVED(3, "已上菜"),
    FINISHED(4, "已完成"),
    CANCELED(5, "已取消");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus of(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(s -> s.code == code)
                .findFirst()
                .orElse(null);
    }

    /**
     * 判断从 from 到 to 的流转是否合法
     */
    public static boolean canTransit(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return switch (from) {
            case PENDING -> to == COOKING || to == CANCELED;
            case COOKING -> to == SERVED;
            case SERVED -> to == FINISHED;
            case FINISHED, CANCELED -> false;
        };
    }

    /** 收银端订单台常用筛选:活跃订单(未完成、未取消) */
    public static Set<Integer> activeCodes() {
        return Collections.unmodifiableSet(
                Arrays.stream(values())
                        .filter(s -> s != FINISHED && s != CANCELED)
                        .map(OrderStatus::getCode)
                        .collect(Collectors.toSet())
        );
    }
}
