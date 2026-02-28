package com.org.after.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结果类
 * @param <T> 数据实体类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    // 状态码：200成功，其他为失败
    private Integer code;

    // 提示信息（如："登录成功"、"参数错误"）
    private String msg;

    // 返回的数据（如：用户信息、列表数据），如果没有数据则为null
    private T data;

    // 定义常用状态码常量
    public static final Integer CODE_SUCCESS = 200;
    public static final Integer CODE_ERROR = 500;
    public static final Integer CODE_AUTH_ERROR = 401;

    /**
     * 成功 - 不带数据
     */
    public static <T> Result<T> success() {
        return new Result<>(CODE_SUCCESS, "操作成功", null);
    }

    /**
     * 成功 - 带数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "操作成功", data);
    }

    /**
     * 成功 - 自定义消息和数据
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(CODE_SUCCESS, msg, data);
    }

    /**
     * 失败 - 默认错误
     */
    public static <T> Result<T> error() {
        return new Result<>(CODE_ERROR, "系统异常，请联系管理员", null);
    }

    /**
     * 失败 - 自定义错误信息
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(CODE_ERROR, msg, null);
    }

    /**
     * 失败 - 自定义状态码和错误信息
     */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }
}