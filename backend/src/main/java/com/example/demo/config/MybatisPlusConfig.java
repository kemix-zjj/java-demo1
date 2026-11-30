package com.example.demo.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 插件配置。
 *
 * 数据流中的位置：Mapper 执行 selectPage 时，分页插件会拦截 SQL，
 * 自动先查 COUNT(*)，再改写为 LIMIT offset, size，最后把总数塞进 Page 对象。
 *
 * 注意：如果忘记注册这个拦截器，selectPage 会「查全表但不分页」，
 * 返回的 total 也会是 0，是接入 MP 时最常见的坑。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件：明确指定数据库类型，MP 才能生成正确的 LIMIT 语法
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
