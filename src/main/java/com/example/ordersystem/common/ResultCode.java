package com.example.ordersystem.common;

import lombok.Getter;

/**
 * 业务错误码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(0, "success"),
    PARAM_ERROR(40000, "参数错误"),
    UNAUTHORIZED(40100, "未登录或登录已过期"),
    FORBIDDEN(40300, "无权限"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "状态冲突,操作不允许"),

    // 业务相关
    DISH_NOT_FOUND(50001, "菜品不存在或已下架"),
    TABLE_NOT_FOUND(50002, "桌台不存在"),
    ORDER_NOT_FOUND(50003, "订单不存在"),
    ORDER_STATUS_INVALID(50004, "订单状态不允许该操作"),
    ORDER_AMOUNT_MISMATCH(50005, "订单金额校验失败"),
    DUPLICATE_ORDER(50006, "请勿重复提交订单"),

    SERVER_ERROR(50000, "服务器内部错误");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
