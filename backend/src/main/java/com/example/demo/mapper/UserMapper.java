package com.example.demo.mapper;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户数据访问接口。
 *
 * 数据流中的位置：Service 调用这里的方法 → MyBatis 根据「全限定接口名 + 方法名」
 * 找到 resources/mapper/UserMapper.xml 中同名的 SQL 并执行 → 返回 Entity / 行数。
 *
 * 注意：这个接口没有实现类，实现由 MyBatis 在启动时动态生成。
 * 接口方法名必须和 XML 里的 id 完全一致（例如 selectById ↔ <select id="selectById">）。
 */
public interface UserMapper {

    /**
     * 新增用户。XML 中配置了 useGeneratedKeys，插入成功后自增 id 会回填到 user.id。
     *
     * @return 受影响行数（正常为 1）
     */
    int insert(User user);

    /**
     * 按主键查询。
     *
     * @return 查不到时返回 null
     */
    User selectById(@Param("id") Long id);

    /**
     * 分页查询：LIMIT offset, size。offset 由 Service 根据 page/size 计算。
     */
    List<User> selectPage(@Param("offset") int offset, @Param("size") int size);

    /**
     * 统计总条数，和 selectPage 组成「一次 count + 一次 limit」的分页方案。
     */
    long countAll();

    /**
     * 统计用户名占用情况，用于新增/更新前的唯一性校验。
     *
     * @param username  待校验的用户名
     * @param excludeId 更新时排除自己；新增时传 null
     */
    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    /**
     * 按主键更新。只更新非空字段，updated_at 由 Service 传入。
     *
     * @return 受影响行数（正常为 1；数据不存在时为 0）
     */
    int updateById(User user);

    /**
     * 按主键删除。
     *
     * @return 受影响行数（正常为 1；数据不存在时为 0）
     */
    int deleteById(@Param("id") Long id);
}
