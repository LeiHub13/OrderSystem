package com.example.ordersystem.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结构
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    private Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> Result<T> success() {
        return new Result<>(0, "success", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(0, "success", data);
    }

    public static <T> Result<T> error(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    public static <T> Result<T> error(ResultCode rc) {
        return new Result<>(rc.getCode(), rc.getMsg(), null);
    }

    /** 用 ResultCode 的状态码 + 自定义详情消息 */
    public static <T> Result<T> error(ResultCode rc, String msg) {
        return new Result<>(rc.getCode(), msg, null);
    }

    public boolean isSuccess() {
        return code != null && code == 0;
    }
}
