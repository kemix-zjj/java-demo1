package com.example.demo.common;

import lombok.Getter;

/**
 * 业务异常。
 *
 * 数据流中的位置：Service 层发现「用户名已存在」「用户不存在」等业务问题时抛出，
 * 由 GlobalExceptionHandler 捕获并转成统一的 Result 错误结构，Controller 不需要写 try/catch。
 *
 * 说明：项目要求的目录结构里没有列出这个文件，但「业务异常统一处理」需要一个载体，
 * 所以放在 common 包下，是整个项目唯一额外增加的类。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务错误码：400 参数/请求问题，404 数据不存在，1001 通用业务校验失败 */
    private final int code;

    public BusinessException(String message) {
        this(1001, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
