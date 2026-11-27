package com.example.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动类。
 *
 * 数据流中的位置：整个后端的入口。
 * 启动时 Spring Boot 会扫描 com.example.demo 下的 Controller / Service / 配置类，
 * @MapperScan 则负责为 mapper 包下的接口生成 MyBatis 代理实现（不需要写实现类）。
 */
@SpringBootApplication
@MapperScan("com.example.demo.mapper")
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
