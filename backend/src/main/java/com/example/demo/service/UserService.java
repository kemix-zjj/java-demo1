package com.example.demo.service;

import com.example.demo.common.PageResult;
import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserQueryRequest;
import com.example.demo.dto.UserUpdateRequest;
import com.example.demo.vo.UserVO;

/**
 * 用户业务接口。
 *
 * 数据流中的位置：Controller 依赖这个接口（而不是实现类），
 * 实现类 UserServiceImpl 负责业务校验、事务、Entity ↔ DTO/VO 转换，并调用 UserMapper。
 * 入参出参全部是 DTO/VO，Entity 不会出现在这一层的对外签名里。
 *
 * 数据访问由 MyBatis-Plus 的 BaseMapper 完成，这里只定义业务语义，不关心 SQL。
 */
public interface UserService {

    /** 新增用户，返回新增后的完整数据（含数据库生成的 id 和时间） */
    UserVO create(UserCreateRequest request);

    /** 分页查询用户列表 */
    PageResult<UserVO> page(UserQueryRequest query);

    /** 按 id 查询用户，不存在时抛业务异常 */
    UserVO getById(Long id);

    /** 按 id 更新用户 */
    void update(Long id, UserUpdateRequest request);

    /** 按 id 删除用户 */
    void delete(Long id);
}
