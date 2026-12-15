package com.shiguang.takeout.common;

/**
 * 统一返回状态码枚举
 * 集中管理 code，避免在代码里硬编码数字
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "请求参数错误"),
    NOT_FOUND(404, "资源不存在"),
    LOGIN_PASSWORD_ERROR(4001, "账号或密码错误"),
    ACCOUNT_DISABLED(4002, "该账号已被禁用，请联系管理员"),
    UNAUTHORIZED(401, "登录已失效，请重新登录"),
    SYSTEM_ERROR(500, "系统繁忙，请稍后再试");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
