# 宠物领养管理系统（SSM 三大框架整合版）

> 《JavaEE 框架开发技术》课程综合项目：在作业一（纯 MyBatis 控制台项目）基础上完整升级为 **Spring 5 + Spring MVC + MyBatis 3 + Druid + Web 页面展示** 的 SSM 整合系统。

- **学生姓名**：赵岚
- **学号**：`202401150336`
- **班级**：2024 级软件工程 3 班
- **专属包路径**：`com.zhaolan202401150336`

---

## 一、核心技术栈与整合亮点

1. **Spring 核心容器 (`applicationContext.xml`)**：
   - 使用 `<context:property-placeholder location="classpath:db.properties"/>` 独立管理数据库连接信息
   - 装配 **Druid** (`com.alibaba.druid.pool.DruidDataSource`) 数据库连接池
   - 配置 `DataSourceTransactionManager` 与 `<tx:annotation-driven/>` 声明式事务管理（新增领养记录自动同步更新宠物状态为「已领养」，删除记录自动回滚恢复状态）
2. **MyBatis 持久层整合 (`mybatis-config.xml` + `SqlSessionFactoryBean` + `MapperScannerConfigurer`)**：
   - 开启下划线转驼峰命名 (`mapUnderscoreToCamelCase = true`)
   - 配置实体类类型别名 (`typeAliasesPackage = com.zhaolan202401150336.entity`)
   - 配置 Mapper XML 扫描 (`classpath:mapper/*.xml`) 与接口代理扫描 (`com.zhaolan202401150336.mapper`)
3. **Spring MVC Web 层 (`spring-mvc.xml` + `web.xml`)**：
   - 配置 `ContextLoaderListener`、`CharacterEncodingFilter`、`DispatcherServlet`
   - 配置 `InternalResourceViewResolver` 视图解析器（`/WEB-INF/views/*.jsp`）
   - 放行 `/static/**` 静态资源（内置离线 `axios.min.js`、`style.css`、`app.js`）
   - 自定义 `DateConverter` 日期类型转换器、`RequestLogInterceptor` 接口耗时拦截器与 `GlobalExceptionHandler` 全局异常处理

---

## 二、数据库设计与关联关系（5 张表）

数据库名：`pet_adoption`（脚本见 [`sql/pet_adoption.sql`](sql/pet_adoption.sql)）

| 表名 | 说明 | 主键 | 外键关系 |
|---|---|---|---|
| `pet_category` | 宠物品类表 | `id` | — |
| `pet` | 宠物档案表 | `id` | `category_id` → `pet_category.id` |
| `adopter` | 领养人表 | `id` | — |
| `adoption_record` | 领养记录表（中间表） | `id` | `pet_id` → `pet.id`，`adopter_id` → `adopter.id` |
| `pet_health` | 宠物健康档案表 | `pet_id` | `pet_id` → `pet.id` |

### 多表关联查询实现（覆盖全部三种关联）

- **一对多（1:N）**：`pet_category` → `pet`
  - Mapper：`PetCategoryMapper.selectCategoryWithPets` / `selectAllWithPets`（`<collection property="pets" ofType="Pet">`）
- **一对一（1:1）**：`pet` → `pet_health`
  - Mapper：`PetMapper.selectPetWithHealth` / `selectAllWithHealth`（`<association property="health" javaType="PetHealth">`）
- **多对多（M:N）**：`adopter` ↔ `pet`（经由 `adoption_record` 中间表）
  - Mapper：`AdopterMapper.selectAdopterWithPets` / `selectAllWithPets`（三表 `LEFT JOIN` + `<collection>`）

---

## 三、项目分层目录结构

```text
├── pom.xml                                       # Maven WAR 工程依赖（Spring 5 + MyBatis 3 + Druid）
├── sql/
│   └── pet_adoption.sql                          # 建库、5张表DDL、外键约束及初始化测试数据
└── src/
    ├── main/
    │   ├── java/com/zhaolan202401150336/
    │   │   ├── config/                           # ApiResult、DateConverter、RequestLogInterceptor、GlobalExceptionHandler
    │   │   ├── entity/                           # 5 个标准 JavaBean 实体类
    │   │   ├── mapper/                           # 5 个 MyBatis Mapper 接口
    │   │   ├── service/ & service/impl/          # 5 个业务接口与实现（含 @Transactional 事务）
    │   │   └── controller/                       # PageController + 5 个 RESTful 控制器
    │   ├── resources/
    │   │   ├── db.properties                     # 数据库连接与 Druid 连接池配置
    │   │   ├── mybatis-config.xml                # MyBatis 核心配置（驼峰转换、别名、SLF4J 日志）
    │   │   ├── applicationContext.xml            # Spring 父容器 + MyBatis 整合 + 事务配置
    │   │   ├── spring-mvc.xml                    # Spring MVC 视图解析、静态资源、拦截器配置
    │   │   ├── logback.xml                       # 日志配置（输出 SQL 与请求耗时）
    │   │   └── mapper/*.xml                      # 5 个 MyBatis XML 映射文件
    │   └── webapp/
    │       ├── WEB-INF/web.xml                   # Web 应用入口配置
    │       ├── WEB-INF/views/index.jsp           # 管理台首页 JSP
    │       └── static/{css,js}/                  # 前端样式、Axios 脚本与交互逻辑
    └── test/
        └── java/com/zhaolan202401150336/
            └── SsmIntegrationTest.java           # Spring + MyBatis 整合与事务单元测试
```

---

## 四、本地部署与运行步骤（IDEA + Tomcat 9 + MySQL 8）

1. **导入数据库**：在 MySQL 8.0（或 Navicat / IDEA Database）中执行 `sql/pet_adoption.sql`。
2. **检查数据库账号密码**：打开 `src/main/resources/db.properties`，按本机实际情况修改 `jdbc.username` 和 `jdbc.password`。
3. **打开项目**：IDEA 选择 `File -> Open`，选中本项目根目录下的 `pom.xml`，以 Maven 项目导入。
4. **运行单元测试验证后端**：右键运行 `SsmIntegrationTest`，验证 5 表 CRUD、声明式事务及三种关联查询全部通过。
5. **配置 Tomcat 9 启动 Web 页面**：
   - IDEA `Run -> Edit Configurations -> + -> Tomcat Server -> Local`（选择 Tomcat 9.0）
   - 在 `Deployment` 页签点击 `+ -> Artifact -> pet-adoption-ssm:war exploded`
   - 启动 Tomcat，浏览器访问 `http://localhost:8080/pet-adoption-ssm/`（或配置的上下文路径）即可体验完整界面。
