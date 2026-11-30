package com.example.demo.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 字段自动填充处理器。
 *
 * 数据流中的位置：Service 调用 insert / updateById 之后、SQL 执行之前，
 * MyBatis-Plus 回调这里，把 createdAt / updatedAt 写进实体对象。
 *
 * 对应 User 实体上的：
 * - createdAt  @TableField(fill = FieldFill.INSERT)
 * - updatedAt  @TableField(fill = FieldFill.INSERT_UPDATE)
 *
 * strictInsertFill / strictUpdateFill 只会填充「值为 null 且标了 fill 注解」的字段，
 * 所以业务代码如果显式设置了时间，也不会被覆盖。
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }
}
