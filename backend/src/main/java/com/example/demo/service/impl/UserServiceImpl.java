package com.example.demo.service.impl;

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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 用户业务实现。
 *
 * 数据流中的位置：Controller 和 Mapper 之间的「业务层」，承担四件事：
 * 1. 业务校验（用户名唯一、用户是否存在）；
 * 2. 组装时间字段、计算分页 offset；
 * 3. Entity ↔ DTO/VO 转换，保证 Entity 不流到 Controller；
 * 4. 调用 Mapper 执行 SQL，并用 @Transactional 控制事务。
 *
 * 构造器注入：类上 @RequiredArgsConstructor 会为 final 字段生成构造器，
 * 等价于手写 public UserServiceImpl(UserMapper userMapper)，不使用 @Autowired 字段注入。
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
     * → userMapper.insert → UserMapper.xml 的 insert → MySQL
     * → 自增 id 回填 → 转成 UserVO 返回。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO create(UserCreateRequest request) {
        String username = request.getUsername().trim();

        // 业务校验：用户名唯一（数据库还有唯一索引兜底，见 GlobalExceptionHandler）
        if (userMapper.countByUsername(username, null) > 0) {
            throw new BusinessException(1001, "用户名已存在：" + username);
        }

        // DTO → Entity，只搬运业务需要的字段
        User user = new User();
        user.setUsername(username);
        user.setEmail(request.getEmail().trim());
        user.setAge(request.getAge());
        // 时间由后端生成，不信任前端传值
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userMapper.insert(user);

        // insert 时配置了 useGeneratedKeys，此时 user.getId() 已是数据库自增值
        // Entity → VO，返回给前端
        return toVO(user);
    }

    /**
     * 分页查询。
     *
     * 数据流：UserQueryRequest → countAll() 查总数 → 计算 offset
     * → selectPage(offset, size) 执行 LIMIT 查询 → List<User>
     * → 逐条转成 UserVO → 装入 PageResult → Controller 再包一层 Result。
     *
     * 这里刻意不用 PageHelper：两条 SQL 都写在 UserMapper.xml 里，看得一清二楚。
     */
    @Override
    public PageResult<UserVO> page(UserQueryRequest query) {
        int page = query.getPage() == null ? 1 : query.getPage();
        int size = query.getSize() == null ? 10 : query.getSize();

        // 第 1 步：单独 count，得到总条数
        long total = userMapper.countAll();

        // 第 2 步：总数为 0 时没必要再查列表
        if (total == 0) {
            return PageResult.of(Collections.emptyList(), 0, page, size);
        }

        // 第 3 步：页码 → offset，例如 page=2、size=10 → offset=10，SQL 为 LIMIT 10, 10
        int offset = (page - 1) * size;
        List<User> users = userMapper.selectPage(offset, size);

        // 第 4 步：Entity 列表 → VO 列表
        List<UserVO> voList = users.stream()
                .map(this::toVO)
                .toList();

        return PageResult.of(voList, total, page, size);
    }

    /**
     * 按 id 查询。
     *
     * 数据流：id → userMapper.selectById → UserMapper.xml 的 selectById → MySQL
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
     * → UserMapper.xml 的 updateById → MySQL → 返回行数。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserUpdateRequest request) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }

        String username = request.getUsername().trim();
        if (userMapper.countByUsername(username, id) > 0) {
            throw new BusinessException(1001, "用户名已存在：" + username);
        }

        // DTO → Entity：id 来自路径参数，updated_at 由后端生成
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(request.getEmail().trim());
        user.setAge(request.getAge());
        user.setUpdatedAt(LocalDateTime.now());

        int rows = userMapper.updateById(user);
        if (rows == 0) {
            // 极端并发场景：查询之后、更新之前这条数据被别人删了
            throw new BusinessException(404, "用户不存在，id=" + id);
        }
    }

    /**
     * 删除用户。
     *
     * 数据流：id → 先查一次确认存在（给出更友好的 404 提示）
     * → userMapper.deleteById → UserMapper.xml 的 deleteById → MySQL → 返回行数。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }

        int rows = userMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "用户不存在，id=" + id);
        }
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
