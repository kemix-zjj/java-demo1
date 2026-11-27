package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分页查询入参（DTO）。
 *
 * 数据流中的位置：Controller 方法参数 → Spring MVC 自动把
 * GET /api/users?page=1&size=10 的查询字符串绑定到这两个字段 →
 * @Valid 校验 → Service 用它计算 offset 和 limit。
 */
@Data
public class UserQueryRequest {

    /** 页码，从 1 开始；不传时默认第 1 页 */
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码不能小于 1")
    private Integer page = 1;

    /** 每页条数；不传时默认 10 条，最大 100 条防止一次查太多 */
    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private Integer size = 10;
}
