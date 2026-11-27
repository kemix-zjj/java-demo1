package com.example.demo.common;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器。
 *
 * 数据流中的位置：Controller / Service 抛出的异常会在这里被统一拦截，
 * 转换成和正常响应完全一致的 Result 结构（HTTP 状态码仍为 200），
 * 这样前端 request.js 只需要判断 body 里的 code，不用区分 HTTP 状态。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：Service 主动抛出，例如用户名重复、用户不存在。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * @RequestBody 上的 @Valid 校验失败（新增、更新接口）。
     * 把第一条/所有字段错误拼成一句提示返回。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        log.warn("参数校验失败：{}", message);
        return Result.error(400, message);
    }

    /**
     * 查询参数绑定到对象时的校验失败（GET /api/users?page=0&size=10）。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        log.warn("参数绑定失败：{}", message);
        return Result.error(400, message);
    }

    /**
     * 直接在方法参数上使用约束注解时抛出的异常（本项目暂未用到，留作扩展）。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException e) {
        log.warn("参数校验失败：{}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    /**
     * 路径参数类型不对，例如 GET /api/users/abc。
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型错误：{}", e.getMessage());
        return Result.error(400, "参数类型错误：" + e.getName());
    }

    /**
     * 请求体不是合法 JSON，或者字段类型对不上。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return Result.error(400, "请求体格式错误");
    }

    /**
     * 数据库唯一索引兜底：并发插入同名用户时，Service 的「先查再插」可能失效，
     * 这里捕获 MySQL 的唯一键冲突，返回和业务校验一致的提示。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("唯一键冲突：{}", e.getMessage());
        return Result.error(1001, "用户名已存在");
    }

    /**
     * 兜底异常：未预料到的系统错误，日志里打印完整堆栈，前端只看到笼统提示。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统繁忙，请稍后再试");
    }
}
