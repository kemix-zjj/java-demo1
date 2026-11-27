package com.example.demo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户视图对象（VO），返回给前端的最终形态。
 *
 * 数据流中的位置：Service 把 Entity 转成 VO → Controller 把 VO 放进 Result.data
 * → Jackson 序列化成 JSON。前端只认识这个结构，Entity 不出 Service 层。
 *
 * 和 Entity 相比：字段完全一样，但它是「对外契约」，
 * 以后表里加了 password 之类的敏感字段，只要 VO 不加，就不会泄露给前端。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String email;

    private Integer age;

    /** 序列化格式固定为 yyyy-MM-dd HH:mm:ss，前端表格直接展示即可 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
