package com.shiguang.takeout.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 *
 * 约定状态码，全项目通用：
 *   code = 200   成功
 *   code = 400   参数错误（空用户名等）
 *   code = 4001  账号或密码错误
 *   code = 401   未登录 / 登录已失效，前端据此跳回登录页
 *   code = 500   系统错误
 *
 * 为什么要统一？前端只需要判断 code，不用为每个接口写一套错误处理。
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = "操作成功";
        return r;
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = "操作成功";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = msg;
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SYSTEM_ERROR.getCode();
        r.msg = msg;
        return r;
    }

    /** 新增：用枚举返回，code 取自 ResultCode */
    public static <T> Result<T> error(ResultCode resultCode) {
        Result<T> r = new Result<>();
        r.code = resultCode.getCode();
        r.msg = resultCode.getMsg();
        return r;
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
