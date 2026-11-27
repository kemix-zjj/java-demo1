package com.example.demo.common;

import lombok.Data;

/**
 * 统一响应体。
 *
 * 数据流中的位置：Controller 把 Service 的结果包装成 Result，
 * Jackson 再把它序列化成 {"code":0,"message":"success","data":...} 返回给前端。
 * 前端 src/api/request.js 的响应拦截器只认这个结构：code === 0 才算成功。
 */
@Data
public class Result<T> {

    /** 0 表示成功；非 0 表示失败，具体含义见 README */
    private int code;

    /** 提示信息，成功时为 "success"，失败时为具体原因 */
    private String message;

    /** 业务数据，失败时为 null */
    private T data;

    public Result() {
    }

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功且没有数据体（新增/修改/删除接口使用） */
    public static <T> Result<T> success() {
        return new Result<>(0, "success", null);
    }

    /** 成功并返回数据（查询接口、新增后返回新对象） */
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "success", data);
    }

    /** 失败：code 由 BusinessException 或全局异常处理器决定 */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
