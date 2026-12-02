# 用户管理 CRUD（Vue3 + Spring Boot + MyBatis-Plus + MySQL）

当前项目属于单服务（单体）架构。

一个专门用来理解「前端页面 → HTTP 请求 → 后端分层 → MyBatis-Plus → MySQL → 响应 → 页面渲染」整条数据流的最小项目。

- 只有一个页面：用户管理的增、删、改、查 + 分页
- 没有登录、权限、路由、UI 组件库
- 后端严格按 Controller → Service → Mapper 分层，Entity / DTO / VO 分离
- 数据访问使用 **MyBatis-Plus 3.5.5**：`BaseMapper` 零 SQL 完成单表 CRUD，`LambdaQueryWrapper` 拼条件，分页插件自动 COUNT + LIMIT，时间字段自动填充
- **没有 UserMapper.xml**：单表 SQL 全部由 MyBatis-Plus 生成

---

## 一、目录结构

```text
Monolithic_demo/
├── backend/                                  # Spring Boot 3 + MyBatis-Plus
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/demo/
│       │   ├── DemoApplication.java          # 启动类 + @MapperScan
│       │   ├── common/
│       │   │   ├── Result.java               # 统一响应体 code/message/data
│       │   │   ├── PageResult.java           # 分页响应体 list/total/page/size
│       │   │   ├── BusinessException.java    # 业务异常（用户名重复、用户不存在）
│       │   │   └── GlobalExceptionHandler.java # @RestControllerAdvice 全局异常处理
│       │   ├── config/
│       │   │   ├── CorsConfig.java           # 全局跨域（放行 localhost:5173）
│       │   │   ├── MybatisPlusConfig.java    # 分页插件 PaginationInnerInterceptor
│       │   │   └── MyMetaObjectHandler.java  # createdAt / updatedAt 自动填充
│       │   ├── controller/
│       │   │   └── UserController.java       # 只收参、校验、调 Service、包 Result
│       │   ├── service/
│       │   │   ├── UserService.java
│       │   │   └── impl/UserServiceImpl.java # 业务 + 事务 + Wrapper/Page + Entity↔VO
│       │   ├── mapper/
│       │   │   └── UserMapper.java           # extends BaseMapper<User>，无 XML
│       │   ├── entity/
│       │   │   └── User.java                 # @TableName / @TableId / @TableField(fill)
│       │   ├── dto/
│       │   │   ├── UserCreateRequest.java    # 新增入参
│       │   │   ├── UserUpdateRequest.java    # 更新入参
│       │   │   └── UserQueryRequest.java     # 分页查询入参
│       │   └── vo/
│       │       └── UserVO.java               # 返回给前端的视图对象
│       └── resources/
│           ├── application.yml               # MySQL / MyBatis-Plus / 端口 / SQL 日志
│           └── db/
│               ├── schema.sql                # 建库建表
│               └── data.sql                  # 16 条测试数据
│
├── frontend/                                 # Vue3 + Vite
│   ├── package.json
│   ├── vite.config.js                        # /api 代理到 8080
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue                           # 用户管理单页面
│       ├── style.css
│       └── api/
│           ├── request.js                    # axios 实例 + 统一拆 Result
│           └── user.js                       # 5 个用户接口
└── README.md
```

> 说明：项目要求的清单里没有 `BusinessException.java`，但「业务异常统一处理」需要一个异常载体，所以放在了 `common` 包下。
>
> 另外新增了两个配置类：`MybatisPlusConfig`（注册分页插件，不注册分页会失效）和 `MyMetaObjectHandler`（自动填充时间字段）。`resources/mapper/UserMapper.xml` 在切换到 MyBatis-Plus 后已删除。

---

## 二、环境要求

| 软件 | 版本 |
| --- | --- |
| JDK | 17+（Spring Boot 3 最低 17） |
| Maven | 3.8+ |
| MySQL | 8.x |
| MyBatis-Plus | 3.5.5（pom.xml 中锁定） |
| Node.js | 18+（Vite 5 要求） |

---

## 三、数据库准备

### 1. 建库建表

```bash
mysql -uroot -p < backend/src/main/resources/db/schema.sql
```

会创建数据库 `demo_db` 和表 `user`（用户名唯一索引 `uk_username`）。

### 2. 初始化测试数据

```bash
mysql -uroot -p < backend/src/main/resources/db/data.sql
```

插入 16 条数据，每页 10 条时刚好可以看到 2 页。脚本用了 `INSERT IGNORE`，重复执行不会报错。

> `schema.sql` / `data.sql` 放在 `db/` 目录下，Spring Boot 不会自动执行，必须手动跑一次。

### 3. 修改连接配置

打开 `backend/src/main/resources/application.yml`，把用户名密码改成你本机的：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的MySQL密码
```

---

## 四、启动后端

```bash
cd backend
mvn spring-boot:run
```

启动成功后会监听 `http://localhost:8080`。

验证：

```bash
curl "http://localhost:8080/api/users?page=1&size=10"
```

控制台会打印 Mapper 包 DEBUG 日志，可以看到 MyBatis-Plus 实际执行的 SQL、参数和返回行数：

```text
==>  Preparing: SELECT COUNT(*) AS total FROM `user`
==>  Preparing: SELECT id,username,email,age,created_at,updated_at FROM `user` ORDER BY id DESC LIMIT ?
==> Parameters: 10(Long)
```

> MyBatis-Plus 的日志由 `logging.level.com.example.demo.mapper: debug` 打开，不需要额外配置 `log-impl`。

---

## 五、启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。

前端请求 `/api/**` 会由 Vite 代理到 `http://localhost:8080`，开发时不需要处理跨域；后端也提供了 `CorsConfig`，你把 `request.js` 的 `baseURL` 直接改成 `http://localhost:8080/api` 也能跑。

---

## 六、接口说明与 curl 示例

所有接口统一前缀 `/api/users`，统一返回：

```json
{ "code": 0, "message": "success", "data": null }
```

约定：**HTTP 状态码始终是 200**，业务成功与否看 `code`（0 成功）。参数错误为 400，数据不存在为 404，业务校验失败为 1001，系统异常为 500。

接口契约和切换 MyBatis-Plus 之前完全一致，前端无需改动。

### 1. 分页查询

```bash
curl "http://localhost:8080/api/users?page=1&size=10"
```

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 16,
        "username": "chuba",
        "email": "chuba@example.com",
        "age": 38,
        "createdAt": "2026-11-27 10:00:00",
        "updatedAt": "2026-11-27 10:00:00"
      }
    ],
    "total": 16,
    "page": 1,
    "size": 10
  }
}
```

### 2. 按 ID 查询

```bash
curl "http://localhost:8080/api/users/1"
```

### 3. 新增

```bash
curl -X POST "http://localhost:8080/api/users" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"testuser@example.com","age":20}'
```

返回新增后的对象（含数据库生成的 `id`、`createdAt`）。

### 4. 更新

```bash
curl -X PUT "http://localhost:8080/api/users/1" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","email":"zhangsan_new@example.com","age":30}'
```

### 5. 删除

```bash
curl -X DELETE "http://localhost:8080/api/users/1"
```

### 6. 错误示例（用户名重复）

```bash
curl -X POST "http://localhost:8080/api/users" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","email":"x@example.com","age":20}'
```

```json
{ "code": 1001, "message": "用户名已存在：zhangsan", "data": null }
```

> Windows PowerShell 里 `curl` 是 `Invoke-WebRequest` 的别名，请改用 `curl.exe` 执行上面的命令，否则 `-X`、`-H` 等参数行为不一致。

---

## 七、数据流详解：以「前端点击新增按钮」为例

下面每一步都标出对应的**文件 + 方法**，建议边跑边打断点/看控制台。

```text
① 用户点击「保存」
   frontend/src/App.vue → submitForm()
   先做前端校验，再判断 form.id 是否存在：没有 id 走 createUser，有 id 走 updateUser

② 调用接口函数
   frontend/src/App.vue → api/user.js → createUser(payload)
   注释里写着它对应后端 POST /api/users

③ 发出 HTTP 请求
   frontend/src/api/user.js → api/request.js 里的 axios 实例
   baseURL = '/api'，实际请求 POST /api/users
   Vite 代理（vite.config.js）把请求从 5173 转发到 8080

④ Controller 接收 + 校验
   backend/.../controller/UserController.java → create(@Valid @RequestBody UserCreateRequest)
   Spring MVC 用 Jackson 把 JSON 反序列化成 UserCreateRequest
   @Valid 触发 DTO 上的 @NotBlank / @Email / @Min 等校验，失败则由 GlobalExceptionHandler 返回 code=400

⑤ Service 业务处理 + DTO 转 Entity
   backend/.../service/impl/UserServiceImpl.java → create(UserCreateRequest)
   1) userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, username)) 校验唯一性
   2) new User()，把 DTO 字段搬进 Entity
   3) 不设置时间：@TableField(fill = ...) + MyMetaObjectHandler 会在 insert 前自动填 createdAt / updatedAt
   4) 调用 userMapper.insert(user)

⑥ Mapper 接口
   backend/.../mapper/UserMapper.java → 继承 BaseMapper<User>
   没有实现类、没有 XML：方法由 MyBatis-Plus 提供，MyBatis 在启动时生成代理

⑦ MyBatis-Plus 生成 SQL
   INSERT INTO `user` (username, email, age, created_at, updated_at) VALUES (?, ?, ?, ?, ?)
   #{} 等价物由 MP 内部处理，最终仍是 JDBC 预编译占位符，不是字符串拼接，天然防 SQL 注入

⑧ MySQL 插入
   InnoDB 写入一行，自增主键生成
   @TableId(type = IdType.AUTO) 让 MP 把主键回填到 user.id
   Mapper 方法返回受影响行数 int（1）

⑨ Service 返回
   UserServiceImpl.create 把 Entity 转成 UserVO（toVO 方法），返回给 Controller
   注意：Entity 到这里就结束，不会再往外传

⑩ Controller 包装 Result
   UserController.create → Result.success(userVO)
   Jackson 序列化：{"code":0,"message":"success","data":{...}}

⑪ 前端响应拦截器
   frontend/src/api/request.js → response.interceptors.response.use
   判断 code === 0，成功则 return res.data，调用方直接拿到 UserVO
   code !== 0 则 window.alert(message) 并 reject

⑫ 刷新列表
   frontend/src/App.vue → submitForm() 里 await loadList()
   loadList → api/user.js getUserList → GET /api/users?page=1&size=10
   后端链路：UserController.page → UserService.page
            → new Page<>(page, size)
            → userMapper.selectPage(page, Wrappers.<User>lambdaQuery().orderByDesc(User::getId))
            → 分页插件先 COUNT(*) 再 LIMIT，总数在 page.getTotal()
            → UserServiceImpl.toVO 逐条转换 → PageResult → Result

⑬ 页面渲染
   loadList 把返回的 { list, total } 赋给 ref：list.value / total.value
   Vue 检测到响应式数据变化，自动重新渲染 table 和分页信息
```

其他操作只是起点和终点不同，中间链路完全一样：

| 操作 | 前端入口 | 请求 | 后端 Service 方法 | MyBatis-Plus 方法 |
| --- | --- | --- | --- | --- |
| 列表 | `loadList()` | `GET /api/users` | `page()` | `selectPage(Page, Wrapper)` |
| 详情 | `openEdit()` | `GET /api/users/{id}` | `getById()` | `selectById` |
| 新增 | `submitForm()`（无 id） | `POST /api/users` | `create()` | `selectCount` + `insert` |
| 编辑 | `submitForm()`（有 id） | `PUT /api/users/{id}` | `update()` | `selectById` + `selectCount` + `updateById` |
| 删除 | `handleDelete()` | `DELETE /api/users/{id}` | `delete()` | `deleteById` |

---

## 八、分层约定速查

| 层 | 文件 | 只做这些事 | 绝对不做这些事 |
| --- | --- | --- | --- |
| Controller | `UserController` | 接参、`@Valid`、调 Service、包 `Result` | 写业务判断、碰 Mapper/Entity |
| Service | `UserService` / `UserServiceImpl` | 业务校验、事务、DTO↔Entity↔VO、拼 Wrapper/Page | 拼 HTTP 响应、写 SQL |
| Mapper | `UserMapper extends BaseMapper<User>` | 继承单表 CRUD；复杂查询可加 `@Select` | 写业务判断 |
| Entity | `User` | 对应表结构 + MP 注解（表名/主键/填充） | 出现在 Controller 出参里 |
| DTO | `UserCreateRequest` 等 | 接收前端入参 + 校验注解 | 直接当 Entity 用 |
| VO | `UserVO` | 定义对前端的输出结构 | 包含敏感字段/内部字段 |

依赖注入统一使用 `@RequiredArgsConstructor` + `private final`，没有字段 `@Autowired`。

### 原生 MyBatis → MyBatis-Plus 对照

| 原生 MyBatis 写法 | MyBatis-Plus 写法 |
| --- | --- |
| `UserMapper.xml` 里手写 `<insert>` / `<update>` / `<delete>` | `userMapper.insert(user)` / `updateById` / `deleteById` |
| 手写 `SELECT ... WHERE id = #{id}` | `userMapper.selectById(id)` |
| 手写 `COUNT(*)` + `LIMIT offset, size` | `new Page<>(page, size)` + `selectPage` + 分页插件 |
| 动态 SQL `<if test="excludeId != null">` | `Wrappers.<User>lambdaQuery().ne(excludeId != null, User::getId, excludeId)` |
| Service 里手写 `setCreatedAt(LocalDateTime.now())` | `@TableField(fill = ...)` + `MyMetaObjectHandler` |
| `@Param("username")` + SQL 查重 | `selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, username))` |

---

## 九、常见问题

**Q：启动报 `Access denied for user 'root'@'localhost'`？**
A：`application.yml` 里的用户名/密码不对，改成你本机的。

**Q：启动报 `Unknown database 'demo_db'`？**
A：还没执行 `schema.sql`，或执行时连的不是同一个 MySQL 实例。

**Q：前端页面提示「网络异常，请确认后端已启动（8080）」？**
A：后端没起来，或者 8080 被占用。可改 `application.yml` 的 `server.port`，同时改 `vite.config.js` 的代理 target。

**Q：为什么列表按 id 倒序？**
A：新增后 `submitForm` 会把页码重置到第 1 页，倒序能让刚插入的数据立刻出现在第一行，方便观察数据流。

**Q：想看完整 SQL？**
A：`application.yml` 已配置 `logging.level.com.example.demo.mapper: debug`，控制台会打印 Preparing / Parameters / Total 三段日志。

**Q：为什么项目里没有 UserMapper.xml 了？**
A：单表 CRUD 全部由 `BaseMapper<User>` 提供，不需要 XML。以后遇到多表关联、复杂统计，仍然可以新增 XML 或使用 `@Select`，二者可以共存。

**Q：分页返回了全部数据、`total` 还是 0？**
A：十有八九是没注册分页插件。检查 `MybatisPlusConfig` 是否把 `PaginationInnerInterceptor` 加进了 `MybatisPlusInterceptor`。

**Q：`updateById` 想把某个字段更新成 null，但没生效？**
A：MyBatis-Plus 默认更新策略是 `NOT_NULL`（只更新非 null 字段）。本项目更新 DTO 三个字段都必填，所以没有影响；确实需要写 null 时，给字段加 `@TableField(updateStrategy = FieldStrategy.IGNORED)` 或改用 `LambdaUpdateWrapper.set(...)`。

**Q：`@TableName` 为什么写成 `` `user` ``（带反引号）？**
A：`user` 是 MySQL 关键字，建表时也用了反引号。MP 会把注解里的表名原样拼进 SQL，带反引号可以避免和关键字冲突。
