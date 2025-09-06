package com.cmq.vo;

import lombok.Data;

/**
 * 统一返回结果封装类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 * @Description: 统一API响应格式
 * @Version: 1.0
 */
@Data
public class R<T> {
    private Integer code; // 状态码：200成功，500失败
    private String msg;   // 消息提示
    private T data;       // 响应数据

    public R() {}

    public R(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 操作成功
     */
    public static <T> R<T> success(T data) {
        return new R<>(200, "操作成功", data);
    }

    /**
     * 操作成功，无返回数据
     */
    public static <T> R<T> success() {
        return new R<>(200, "操作成功", null);
    }

    /**
     * 操作成功，自定义消息
     */
    public static <T> R<T> success(String msg, T data) {
        return new R<>(200, msg, data);
    }

    /**
     * 操作失败
     */
    public static <T> R<T> error(String msg) {
        return new R<>(500, msg, null);
    }

    /**
     * 操作失败，自定义状态码
     */
    public static <T> R<T> error(Integer code, String msg) {
        return new R<>(code, msg, null);
    }
}