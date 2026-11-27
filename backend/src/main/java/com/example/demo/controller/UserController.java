package com.example.demo.controller;

import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserQueryRequest;
import com.example.demo.dto.UserUpdateRequest;
import com.example.demo.service.UserService;
import com.example.demo.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口层。
 *
 * 数据流中的位置：HTTP 请求进入后端的第一站。
 * 职责被刻意压到最小：接收参数 → 触发 @Valid 校验 → 调 Service → 包装 Result 返回。
 * 这里没有 if/else 业务判断，也没有 Entity、SQL 相关代码。
 *
 * 构造器注入：@RequiredArgsConstructor 为 final 字段生成构造器，禁止 @Autowired 字段注入。
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 新增用户。
     *
     * POST /api/users
     * 请求体：{"username":"lisi","email":"lisi@example.com","age":20}
     *
     * @Valid 会校验 UserCreateRequest 上的注解，失败时抛异常，
     * 由 GlobalExceptionHandler 统一返回 code=400 的 Result。
     */
    @PostMapping
    public Result<UserVO> create(@Valid @RequestBody UserCreateRequest request) {
        // Controller 不组装 Entity，直接拿 Service 返回的 VO
        return Result.success(userService.create(request));
    }

    /**
     * 分页查询用户列表。
     *
     * GET /api/users?page=1&size=10
     * 查询参数由 Spring MVC 自动绑定到 UserQueryRequest，@Valid 同样生效。
     */
    @GetMapping
    public Result<PageResult<UserVO>> page(@Valid UserQueryRequest query) {
        return Result.success(userService.page(query));
    }

    /**
     * 按 id 查询用户。
     *
     * GET /api/users/1
     * @PathVariable 把 URL 中的 {id} 绑定到方法参数，并自动转成 Long。
     */
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 更新用户。
     *
     * PUT /api/users/1
     * 请求体同新增：{"username":"lisi","email":"lisi@example.com","age":21}
     * id 只从路径取，保证「改哪条」和「改成什么」两个信息来源不冲突。
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        userService.update(id, request);
        // 更新成功不需要返回业务数据，data 为 null
        return Result.success();
    }

    /**
     * 删除用户。
     *
     * DELETE /api/users/1
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }
}
