package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.User;

/**
 * 用户数据访问接口。
 *
 * 数据流中的位置：Service 调用这里的方法 → MyBatis-Plus 生成代理 →
 * BaseMapper 内置的 SQL（INSERT / SELECT / UPDATE / DELETE）→ MySQL。
 *
 * 和原生 MyBatis 的区别：
 * - 不需要写 UserMapper.xml，也不用手写 @Select/@Insert；
 * - 继承 BaseMapper<User> 就自带 insert / selectById / updateById / deleteById / selectPage 等方法；
 * - 复杂 SQL 仍然可以在这里补 @Select 注解或额外的 XML，BaseMapper 不限制。
 *
 * 接口没有实现类，实现由 MyBatis 在启动时动态生成（DemoApplication 上的 @MapperScan）。
 */
public interface UserMapper extends BaseMapper<User> {
}
