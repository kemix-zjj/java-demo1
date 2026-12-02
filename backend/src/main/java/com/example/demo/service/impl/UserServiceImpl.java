package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.BusinessException;
import com.example.demo.common.PageResult;
import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserQueryRequest;
import com.example.demo.dto.UserUpdateRequest;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import com.example.demo.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户业务实现（MyBatis-Plus 版）。
 *
 * 数据流中的位置：Controller 和 Mapper 之间的「业务层」，承担四件事：
 * 1. 业务校验（用户名唯一、用户是否存在）；
 * 2. 组装查询条件（LambdaQueryWrapper）和分页参数（Page）；
 * 3. Entity ↔ DTO/VO 转换，保证 Entity 不流到 Controller；
 * 4. 调用 BaseMapper 执行 SQL，并用 @Transactional 控制事务。
 *
 * MyBatis-Plus 带来的变化：
 * - 不再手写 SQL：insert / selectById / updateById / deleteById 都由 BaseMapper 提供；
 * - 条件用 LambdaQueryWrapper 拼，字段名写成 User::getUsername，编译期就能发现笔误；
 * - 分页只传 Page 对象，LIMIT 和 COUNT 由分页插件自动完成；
 * - createdAt / updatedAt 由 MyMetaObjectHandler 自动填充，Service 不再出现 LocalDateTime.now()。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /** 由 Spring 注入 MyBatis 动态生成的代理对象 */
    private final UserMapper userMapper;

    /**
     * 新增用户。
     *
     * 数据流：UserCreateRequest → 唯一性校验 → 组装 User 实体
     * → userMapper.insert → BaseMapper 自动生成 INSERT → MySQL
     * → 自增 id 回填 + 时间字段自动填充 → 转成 UserVO 返回。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    //  @Transactional 它把方法体包成一个"全做完"或"全不做"的整体，并声明遇到任何异常都要撤销。
    public UserVO create(UserCreateRequest request) {
        String username = request.getUsername().trim();

        // 业务校验：用户名唯一（数据库还有唯一索引兜底，见 GlobalExceptionHandler）
        if (usernameExists(username, null)) {
            throw new BusinessException(1001, "用户名已存在：" + username);
        }

        // DTO → Entity，只搬运业务需要的字段；时间由 MyMetaObjectHandler 填充
        User user = new User();
        user.setUsername(username);
        user.setEmail(request.getEmail().trim());
        user.setAge(request.getAge());

        userMapper.insert(user);

        // insert 后 user.getId() 已是数据库自增值，createdAt / updatedAt 也已被填充
        // Entity → VO
        return toVO(user);
    }

    /**
     * 分页查询（支持按用户名模糊搜索）。
     *
     * 数据流：UserQueryRequest → new Page<>(page, size) → 按需追加 like 条件
     * → userMapper.selectPage → 分页插件先 COUNT 再 LIMIT
     * → Page<User> → 逐条转 UserVO → 装入 PageResult。
     *
     * 不需要自己算 offset，也不需要单独调 countAll：
     * 分页插件会生成 SELECT COUNT(*) 和 LIMIT ?, ?，总数放在 page.getTotal()。
     * COUNT 和查询复用同一个 Wrapper，所以 total 天然是「符合关键字」的条数。
     */
    @Override
    public PageResult<UserVO> page(UserQueryRequest query) {
        int pageNum = query.getPage() == null ? 1 : query.getPage();
        int size = query.getSize() == null ? 10 : query.getSize();

        // 先把条件容器建好，再按需追加条件。
        // like 写进 WHERE 片段、orderByDesc 写进 ORDER BY 片段，wrapper 内部是分开存的，
        // 所以调用先后不影响最终 SQL；这里按「先过滤、后排序」书写只是为了读起来顺
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        if (StringUtils.hasText(query.getUsername())) {
            // MP 会自动拼成 username LIKE '%关键字%'，不要手写百分号
            wrapper.like(User::getUsername, query.getUsername().trim());
        }
        wrapper.orderByDesc(User::getId);

        Page<User> pageParam = new Page<>(pageNum, size);
        Page<User> pageData = userMapper.selectPage(pageParam, wrapper);

        List<UserVO> voList = pageData.getRecords().stream()
                .map(this::toVO)
                .toList();

        return PageResult.of(voList, pageData.getTotal(), pageNum, size);
    }

    /**
     * 按 id 查询。
     *
     * 数据流：id → userMapper.selectById → BaseMapper 生成 SELECT ... WHERE id = ?
     * → User（可能为 null）→ 不存在则抛业务异常 → 存在则转 VO。
     */
    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }
        return toVO(user);
    }

    /**
     * 更新用户。
     *
     * 数据流：id + UserUpdateRequest → 查旧数据确认存在 → 用户名唯一性校验（排除自己）
     * → 组装 User（只填需要更新的字段）→ userMapper.updateById
     * → BaseMapper 生成 UPDATE ... WHERE id = ? → MySQL → 返回行数。
     *
     * 注意：MP 默认的更新策略是「只更新非 null 字段」，
     * 这里 username / email / age 都来自必填 DTO，效果和原来的动态 SQL 一致。
     * updatedAt 由 MyMetaObjectHandler 在 updateFill 里补上。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserUpdateRequest request) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }

        String username = request.getUsername().trim();
        if (usernameExists(username, id)) {
            throw new BusinessException(1001, "用户名已存在：" + username);
        }

        // DTO → Entity：id 来自路径参数，updatedAt 由自动填充处理
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(request.getEmail().trim());
        user.setAge(request.getAge());

        int rows = userMapper.updateById(user);
        if (rows == 0) {
            // 极端并发场景：查询之后、更新之前这条数据被别人删了
            throw new BusinessException(404, "用户不存在，id=" + id);
        }
    }

    /**
     * 删除用户。
     *
     * 数据流：id → userMapper.deleteById → BaseMapper 生成 DELETE ... WHERE id = ?
     * → 返回受影响行数，0 行说明数据不存在。
     *
     * 不再需要先 selectById：deleteById 的返回值已经能区分「删掉了」和「本来就没有」。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = userMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }
    }

    /**
     * 用户名唯一性校验。
     *
     * LambdaQueryWrapper 会生成：
     * SELECT COUNT(*) FROM `user` WHERE username = ? [AND id <> ?]
     * 条件里的字段用 User::getUsername 引用，改字段名时 IDE 会一起重命名。
     *
     * @param excludeId 更新时排除自己；新增时传 null，ne 条件自动跳过
     */
    private boolean usernameExists(String username, Long excludeId) {
        Long count = userMapper.selectCount(
                Wrappers.<User>lambdaQuery()
                        .eq(User::getUsername, username)
                        .ne(excludeId != null, User::getId, excludeId)
        );
        return count > 0;
    }

    /**
     * Entity → VO 转换。
     *
     * 只做字段搬运，不写业务逻辑；所有对外返回都必须经过这一步，
     * 保证 Controller / 前端永远接触不到 Entity。
     */
    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setAge(user.getAge());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setUpdatedAt(user.getUpdatedAt());
        return vo;
    }
}
