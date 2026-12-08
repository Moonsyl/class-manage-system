# 高校班级管理系统（选题三）— JavaWeb 实现框架

> 《面向对象程序设计课程设计》2026 · Web(B/S) 项目
> 技术栈：JSP + Servlet + JDBC + MySQL，部署于 Tomcat 8/9

## 一、功能清单（对应考核方案选题3）

| 模块 | 管理员 | 普通用户 |
|------|--------|----------|
| 登录 | admin / 123456 | 学号 / 123456（如 2024001） |
| 仪表盘 | ✅ 查看 | ✅ 查看 |
| 班级人员管理 | 增删改查、搜索筛选 | 仅查看 |
| 班委会管理 | 任命 / 免职 | 仅查看 |
| 值日安排管理 | 增删改 + 按时间段查询 | 仅查看 |
| 班级活动记录 | 增删改 + 按时间段/类型查询 | 仅查看 |
| 班级留言簿 | 回复、删除 | 发表留言 |
| 查询与统计 | 按时间段统计活动/值日/留言 | ✅ |
| 反射测试页 | ✅ 在线测试字符串调用 | ✅ |

## 二、两大考核要点的实现（汇报重点）

### 1. 反射机制 —— 将字符串作为函数名调用

**核心代码：`src/com/classmanage/servlet/BaseServlet.java`**

```java
// 1. 从请求中取出方法名字符串（如 method=delete）
String methodName = request.getParameter("method");
// 2. 反射：按"字符串函数名 + 参数类型"在子类中查找方法
Method method = this.getClass().getDeclaredMethod(methodName,
        HttpServletRequest.class, HttpServletResponse.class);
// 3. 反射调用（字符串作为函数名调用的实现）
Object result = method.invoke(this, request, response);
```

- 每个模块只有一个 Servlet（如 `PersonServlet`），内部 `index/add/update/delete` 等
  方法全部由反射按名称分发，避免大量 if-else。
- `util/ReflectUtil.java` 提供更通用的 `invoke(类名字符串, 方法名字符串, 参数)`，
  可动态加载任意类并调用 —— 在 **反射测试页**（/reflect）可在线演示：
  - 类名 `com.classmanage.service.PersonService`
  - 方法名 `greet`，参数 `张明` → 返回 `"你好, 张明! 本条字符串由反射机制调用"`
  - 方法名 `count`（无参）→ 返回班级人数

### 2. Map / HashMap 功能实现

| 位置 | 映射关系 | 用途 |
|------|----------|------|
| `service/PersonService.java` | `HashMap<学号, 人员对象>`（对应方案中 <用户号,卡号>） | 人员缓存，按学号 O(1) 查找人，班委/值日/留言展示姓名 |
| `service/StatsService.java` | `HashMap<活动类型, 场次>`、`HashMap<姓名, 值日次数>`、`HashMap<留言人, 条数>` | 按时间段统计聚合 |
| `service/StatsService.java` | `TreeMap<月份, 场次>` | 月度趋势（自动按月排序） |

汇报演示建议：在统计页选择时间段，观察由 HashMap 聚合出的四张统计图；
在反射测试页输入学号查看 `PersonService.findByNo()` 的 O(1) 查询效果。

## 三、部署步骤（Eclipse / Tomcat 9）

1. **建库**：用 Navicat 或命令行执行 `sql/classmanage.sql`（自动建库 classmanage + 初始数据）。
2. **改配置**：修改 `src/db.properties` 中的数据库账号密码（默认 root/123456）。
3. **导入工程**：Eclipse → File → Import → Web → Dynamic Web Project（或新建后拷贝
   `src/` 与 `WebContent/` 进去），Target runtime 选择 Tomcat 9。
   需要把 `mysql-connector-j-x.x.x.jar` 放入 `WebContent/WEB-INF/lib/`。
4. **启动**：右键工程 → Run on Server，访问
   `http://localhost:8080/工程名/login`。
5. **登录**：admin / 123456（管理员）或 2024001 / 123456（普通用户）。

## 四、工程结构

```
backend/
├── sql/classmanage.sql                    # 建库脚本 + 初始数据
├── src/
│   ├── db.properties                      # 数据库连接配置
│   └── com/classmanage/
│       ├── model/                         # 实体类 Person/Committee/Duty/Activity/Message/User
│       ├── dao/                           # JDBC 数据访问层
│       ├── service/
│       │   ├── PersonService.java         # 【HashMap】<学号,人员> 缓存映射
│       │   └── StatsService.java          # 【HashMap】统计聚合
│       ├── servlet/
│       │   ├── BaseServlet.java           # 【反射】按方法名分发请求
│       │   ├── LoginFilter.java           # 登录过滤器
│       │   └── Login/Person/Committee/Duty/Activity/Message/Stats/MainServlet
│       └── util/
│           ├── DBUtil.java                # JDBC 工具（PreparedStatement 防注入）
│           └── ReflectUtil.java           # 【反射】通用字符串调用工具
└── WebContent/
    ├── style.css login.jsp index.jsp main.jsp persons.jsp committee.jsp
    ├── duty.jsp activity.jsp message.jsp stats.jsp reflect.jsp
    └── WEB-INF/web.xml nav.jspf
```

## 五、界面说明

页面样式与 `prototype/index.html`（高保真前端原型）完全同风格：
亮色背景 + 蓝紫渐变主色 + 卡片式布局。原型可直接浏览器打开演示交互，
正式系统以本 JSP 工程为准。
