package com.shiguang.takeout.common;

import lombok.Getter;

/**
 * 业务异常
 *
 * 用法：service 层发现业务规则不满足时，直接 throw new BusinessException("验证码不正确")。
 * 不用写 try-catch —— 由 GlobalExceptionHandler 统一捕获并转成 Result.error(code, msg)。
 *
 * 好处：业务代码只关心「什么时候该拦」，不关心「怎么返回给前端」。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 错误码，由 GlobalExceptionHandler 取出放进 Result.code */
    private final int code;

    /** 只传 message：默认业务错误码，老代码不用改 */
    public BusinessException(String message) {
        this(500, message);
    }

    /** 传 ResultCode 枚举：用于密码错误等需要明确 code 的场景 */
    public BusinessException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMsg());
    }

    /** 自定义 code + message */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
