# diary-system 家庭版学习工作台（含教资备考）

基于 Spring Boot 3 + MyBatis-Plus + MySQL 8 + Redis 的家庭学习工作台。

系统从「个人日记」演进为「家长 + 孩子」的家庭版学习台，并在 v4 增加家长自用的「小学教资备考打卡」模块：

| 版本 | 内容 |
|------|------|
| v1 | 用户、日记、JWT + Redis 鉴权、单页前端 |
| v2 | 工作日志字段（今日完成 / 明日计划 / 学习时长 / 学科 / 标签 / 置顶） |
| v3 | 家庭版（家长 / 孩子绑定、家长查看孩子数据）、学科字典、学习任务（今日清单 + 勾选打卡 + 星星奖励） |
| v4 | 教资备考（102 天打卡计划、1-2-4-7 天背诵复盘、模考记录、资料清单、进度看板） |

## 技术栈

- **后端框架**：Spring Boot 3.2.5
- **ORM框架**：MyBatis-Plus 3.5.5（Lambda 条件构造器 + 分页插件 + 逻辑删除）
- **数据库**：MySQL 8.0+
- **缓存**：Redis（Token 白名单，登出立即失效）
- **认证**：JWT（jjwt 0.12.5）
- **密码加密**：BCrypt
- **接口文档**：Knife4j (OpenAPI 3)
- **工具类**：Hutool
- **测试**：JUnit 5 + Mockito（纯单元测试，不启动容器）
- **JDK版本**：17

## 项目结构

```
diary-system/
├── src/main/java/com/example/diary/
│   ├── DiaryApplication.java          # 启动类
│   ├── common/                        # 通用模块
│   │   ├── Result.java                # 统一返回结果
│   │   ├── ResultCode.java            # 结果码枚举
│   │   └── PageResult.java            # 分页结果
│   ├── config/                        # 配置类
│   │   ├── MybatisPlusConfig.java     # MyBatis-Plus 配置（分页/自动填充）
│   │   ├── RedisConfig.java           # Redis 配置
│   │   ├── WebMvcConfig.java          # 拦截器与静态资源
│   │   └── Knife4jConfig.java         # 接口文档配置
│   ├── controller/                    # 控制层
│   │   ├── UserController.java        # 登录/注册/登出/用户信息/孩子列表
│   │   ├── DiaryController.java       # 学习日志
│   │   ├── SubjectController.java     # 学科字典
│   │   ├── TaskController.java        # 学习任务
│   │   └── ExamController.java        # 教资备考
│   ├── service/                       # 服务层
│   │   ├── UserService.java           # 含 resolveViewUserId（家长视角收敛）
│   │   ├── DiaryService.java
│   │   ├── SubjectService.java
│   │   ├── TaskService.java
│   │   ├── ExamService.java
│   │   └── impl/                      # 对应实现类
│   ├── mapper/                        # 数据访问层
│   │   ├── UserMapper.java
│   │   ├── DiaryMapper.java
│   │   ├── SubjectMapper.java
│   │   ├── TaskMapper.java
│   │   └── ExamPlanMapper.java        # 另有 Recall / Mock / Material Mapper
│   ├── entity/                        # 实体类
│   │   ├── User.java                  # 含 role / grade / parentId
│   │   ├── Diary.java
│   │   ├── Subject.java
│   │   ├── Task.java
│   │   ├── ExamPlan.java              # 备考计划（102 天）
│   │   ├── ExamRecall.java            # 背诵追踪（1-2-4-7 天）
│   │   ├── ExamMock.java              # 模考记录
│   │   └── ExamMaterial.java          # 备考资料清单
│   ├── dto/
│   │   ├── request/                   # 入参 DTO（含 ExamPlanQueryRequest 等）
│   │   └── response/                  # 出参 VO（含 ExamOverviewVO 等）
│   ├── exception/                     # BusinessException + GlobalExceptionHandler
│   ├── interceptor/                   # LoginInterceptor
│   └── util/                          # Jwt / Password / Redis / UserContext
├── src/main/resources/
│   ├── application.yml                # 端口、数据源、Redis、JWT、MyBatis-Plus
│   ├── static/index.html              # 单页前端（学习日志 / 写日志 / 今日任务 / 统计 / 教资备考）
│   ├── mapper/                        # DiaryMapper.xml / TaskMapper.xml / ExamPlanMapper.xml / UserMapper.xml
│   └── db/
│       ├── schema.sql                 # v4 全量初始化（含 DROP，含 v4 建表与种子数据）
│       ├── upgrade_v2_work_log.sql    # 增量：工作日志字段
│       ├── upgrade_v3_study.sql       # 增量：家庭版 + 学科 + 学习任务
│       └── upgrade_v4_exam.sql        # 增量：教资备考四张表 + 种子数据
├── docs/架构设计文档.md                # 架构与设计说明
└── pom.xml
```

## 快速开始

### 1. 环境准备

- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+（或直接用内置 Wrapper）

### 2. 数据库初始化

```bash
# 全新环境：建表 + v4 种子数据（脚本开头会 DROP TABLE，会清空已有数据）
mysql -u root -p < src/main/resources/db/schema.sql

# 已有旧库（不希望丢数据）：按版本顺序执行增量脚本，不要重跑 schema.sql
mysql -u root -p < src/main/resources/db/upgrade_v2_work_log.sql
mysql -u root -p < src/main/resources/db/upgrade_v3_study.sql
mysql -u root -p < src/main/resources/db/upgrade_v4_exam.sql
```

> 种子数据中的 `user_id` 通过 `SELECT id FROM sys_user WHERE username = 'parent'` 动态解析，
> 不硬编码固定 ID，因此家长账号不一定是 `id = 1` 也能正确关联备考数据。

### 3. 修改配置

修改 `application.yml` 中的数据库和 Redis 连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/diary_system
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### 4. 启动项目

项目已内置 Maven Wrapper，无需本机安装 Maven（Windows 用 `mvnw.cmd`，Linux/macOS 用 `./mvnw`）：

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

运行单元测试（不需要 MySQL 和 Redis）：

```bash
mvnw.cmd test
```

### 5. 访问系统页面

启动后访问首页即可使用图形界面：

- 系统页面：http://localhost:8080/
- 接口文档（Knife4j）：http://localhost:8080/doc.html

首页是 `src/main/resources/static/index.html`，纯原生 HTML + JS，无需 Node 环境，直接调用本项目的 REST 接口。
页面共五个页签：学习日志、写日志、今日任务、学习统计、教资备考（仅家长账号显示）。

## 测试账号

`schema.sql` 内置一套家庭版测试数据，密码统一为 `123456`（BCrypt 加密入库）：

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| parent | 123456 | parent | 家长，可查看已绑定孩子的日志 / 任务 / 统计，并使用教资备考模块 |
| xiaoming | 123456 | student | 二年级学生，parent_id 指向家长 |
| xiaohong | 123456 | student | 三年级学生，parent_id 指向家长 |

家长登录后可通过「查看孩子」切换视角，前端会在请求中带上 `viewUserId` 参数。

## 功能模块说明

### 学习日志（v1 / v2）

- 记录标题、正文、心情、天气、学科、标签、置顶
- v2 增加学习日志字段：今日完成（workDone）、明日计划（planNext）、学习时长（studyMinutes）
- 统计接口聚合总数、累计时长、按月分布、标签分布、学科分布

### 学习任务（v3）

- 今日任务清单：按截止日期查询当天任务，支持优先级（高 / 中 / 低）
- 勾选打卡：`PATCH /api/task/{id}/toggle` 在「待办 / 已完成」之间切换，并写入完成时间
- 星星奖励：每条任务带 `rewardStar`，完成后计入统计
- 新增任务时未传字段自动补齐默认值（状态待办、优先级中、奖励 1 星）

### 家庭版（v3）

- `sys_user` 增加 `role`（parent / student）、`grade`、`parent_id`
- `GET /api/user/children`：家长查询已绑定的孩子列表
- 所有查询类接口支持可选参数 `viewUserId`，统一由 `UserServiceImpl.resolveViewUserId` 校验：
  1. 不传或传自己 → 查看自己
  2. 当前账号不是 `parent` → 拒绝
  3. 目标用户未绑定到当前家长 → 拒绝（返回「参数错误」而非「无权限」，不泄露数据是否存在）
- **查看模式为只读**：家长切换到孩子数据后，前端会拦截新增 / 修改 / 删除操作并提示；
  后端写入接口一律使用 `UserContext.getUserId()`，不做视角转换

### 教资备考（v4）

- **102 天打卡计划**：`biz_exam_plan` 按 `seq`（第几天）+ `plan_date` + `stage`（阶段）+ `subject`（科一 / 科二）组织，`done` 状态 `0=未开始`、`1=完成(√)`、`2=未完成(×)`，并记录实际时长与复盘笔记
- **1-2-4-7 天背诵复盘**：`biz_exam_recall`（40 条）记录首背日期与第 2 / 4 / 7 天复习日期，掌握度 A / B / C，列表可按「今日应复习」筛选
- **模考记录**：`biz_exam_mock`（10 条）记录考试日期、科一 / 科二得分、是否手写、问题与下一步
- **资料清单**：`biz_exam_material`（15 条）按 免费 / 必买 / 可选 / 不买 四档归类，支持待办 / 已办切换
- **进度看板**：`GET /api/exam/overview` 汇总计划天数、完成率、各科完成数、模考与背诵进度

## 接口列表

> 所有接口统一返回 `{code, message, data, timestamp}`，`code = "00000"` 表示成功。
> 标注「支持 viewUserId」的接口均可追加 `?viewUserId=孩子ID`，由家长查看孩子数据。

### 用户模块 `/api/user`

| 接口 | 方法 | 路径 | 说明 | 是否需要登录 |
|------|------|------|------|-------------|
| 用户登录 | POST | `/api/user/login` | 用户名密码登录，返回 JWT | 否 |
| 用户注册 | POST | `/api/user/register` | 新用户注册 | 否 |
| 用户登出 | POST | `/api/user/logout` | 删除 Redis 中的 Token，立即失效 | 是 |
| 获取用户信息 | GET | `/api/user/info` | 当前用户信息（不含密码 / Token） | 是 |
| 孩子列表 | GET | `/api/user/children` | 家长查询绑定的孩子 | 是 |

### 学习日志模块 `/api/diary`

| 接口 | 方法 | 路径 | 说明 | 是否需要登录 |
|------|------|------|------|-------------|
| 新增日志 | POST | `/api/diary` | 创建学习日志 | 是 |
| 更新日志 | PUT | `/api/diary` | 修改日志（body 带 id） | 是 |
| 删除日志 | DELETE | `/api/diary/{id}` | 逻辑删除 | 是 |
| 日志详情 | GET | `/api/diary/{id}` | 支持 viewUserId | 是 |
| 分页查询 | GET | `/api/diary/page` | 关键词 / 标签 / 心情 / 学科 / 日期筛选，支持 viewUserId | 是 |
| 今日日志 | GET | `/api/diary/today` | 今天创建的日志，置顶优先，支持 viewUserId | 是 |
| 学习统计 | GET | `/api/diary/stats` | 总数、时长、任务完成、星星、学科分布，支持 viewUserId | 是 |

### 学科模块 `/api/subject`

| 接口 | 方法 | 路径 | 说明 | 是否需要登录 |
|------|------|------|------|-------------|
| 学科列表 | GET | `/api/subject/list` | 返回学科字典（名称 / 颜色 / 图标 / 排序） | 是 |

### 学习任务模块 `/api/task`

| 接口 | 方法 | 路径 | 说明 | 是否需要登录 |
|------|------|------|------|-------------|
| 新增任务 | POST | `/api/task` | 创建任务，自动补齐默认值 | 是 |
| 更新任务 | PUT | `/api/task` | 修改任务，未传字段保留原值 | 是 |
| 删除任务 | DELETE | `/api/task/{id}` | 逻辑删除，校验归属 | 是 |
| 切换状态 | PATCH | `/api/task/{id}/toggle` | 待办 ⇄ 已完成 | 是 |
| 任务详情 | GET | `/api/task/{id}` | 支持 viewUserId | 是 |
| 分页查询 | GET | `/api/task/page` | 按状态 / 学科 / 日期筛选，支持 viewUserId | 是 |
| 今日任务 | GET | `/api/task/today` | 截止日期为今天的任务，支持 viewUserId | 是 |

### 教资备考模块 `/api/exam`

| 接口 | 方法 | 路径 | 说明 | 是否需要登录 |
|------|------|------|------|-------------|
| 进度看板 | GET | `/api/exam/overview` | 计划天数、完成率、各科完成数、模考与背诵进度，支持 viewUserId | 是 |
| 当日计划 | GET | `/api/exam/plan/day` | `?date=yyyy-MM-dd`，用于今日打卡与补打卡，支持 viewUserId | 是 |
| 全周期计划 | GET | `/api/exam/plan/page` | 按阶段 / 科目 / 状态筛选 102 天计划，支持 viewUserId | 是 |
| 打卡 | PUT | `/api/exam/plan/{id}/check` | 标记 √ / × / 取消打卡，校验归属 | 是 |
| 背诵列表 | GET | `/api/exam/recall/list` | 1-2-4-7 天复盘列表，`?onlyDue=true` 只看今日应复习，支持 viewUserId | 是 |
| 更新背诵 | PUT | `/api/exam/recall/{id}` | 首背 / 第 2、4、7 天复习日期与掌握度 A/B/C | 是 |
| 模考列表 | GET | `/api/exam/mock/list` | 真题与模考得分记录，支持 viewUserId | 是 |
| 更新模考 | PUT | `/api/exam/mock/{id}` | 考试日期、科一 / 科二得分、是否手写、问题与下一步 | 是 |
| 资料清单 | GET | `/api/exam/material/list` | `?category=免费/必买/可选/不买` 四档筛选，支持 viewUserId | 是 |
| 更新资料 | PUT | `/api/exam/material/{id}/status` | 切换待办 / 已办 | 是 |

## 单元测试

```bash
mvnw.cmd test
```

全部为纯单元测试：用 Mockito 隔离 Mapper / Redis，不启动 Spring 容器，也不依赖 MySQL / Redis。

| 测试类 | 用例数 | 覆盖内容 |
|--------|--------|----------|
| `DiaryServiceImplTest` | 13 | 新增 / 更新 / 删除校验、越权拦截、分页条件、今日、统计聚合 |
| `ExamServiceImplTest` | 25 | 看板零值与统计、补打卡标记、计划分页默认值、打卡权限、背诵筛选与排序、模考与资料状态 |
| `TaskServiceImplTest` | 20 | 新增默认值、更新保留字段、删除归属校验、打卡切换、分页默认参数、今日任务 |
| `SubjectServiceImplTest` | 5 | 学科列表转换、空表、非法 ID、详情 |
| `JwtUtilTest` | 4 | Token 生成、解析、非法 Token、过期 |
| `PasswordUtilTest` | 4 | 加密、校验、空值、错误密码 |
| `PageResultTest` | 4 | 分页结果构建、null 兜底、页数计算 |
| **合计** | **75** | 全部通过 |

> 注意：`LambdaQueryWrapper` 脱离容器时会因缺少 `TableInfo` 缓存报错，测试类在 `@BeforeAll` 中通过
> `TableInfoHelper.initTableInfo(...)` 手动注册实体，写法参考 `DiaryServiceImplTest`。

## 设计规范

### 遵循《阿里巴巴Java开发手册》

1. **命名规范**：类名大驼峰，方法名小驼峰，常量全大写下划线分隔
2. **异常处理**：业务异常使用BusinessException，全局统一捕获处理
3. **返回结果**：统一Result封装，错误码遵循A/B/C分级规范
4. **参数校验**：使用Jakarta Validation进行入参校验
5. **日志规范**：使用SLF4J + Lombok @Slf4j，异常日志包含堆栈信息
6. **安全规范**：密码BCrypt加密、JWT认证、接口权限校验、家长视角绑定校验
7. **数据库规范**：逻辑删除、自动填充时间、索引设计、全量脚本与增量脚本分离