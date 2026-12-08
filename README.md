# 智慧养老管理后台 Demo（Smart Eldercare Backend）

基于 **Java 17 + Spring Boot 3.4 + MyBatis 3.0 + MySQL 8.4** 构建的轻量级机构/居家养老核心业务后台示例项目，涵盖**长者档案管理、护理服务留痕、养老服务预约确认及可视化联调面板**。

---

## 一、 技术栈

- **后端框架**：Java 17、Spring Boot 3.4.3（Web、Validation、Transaction）
- **持久层与数据库**：MyBatis 3.0.4（XML 动态 SQL）、MySQL 8.4
- **单元测试**：JUnit 5 + Mockito（Service 核心业务边界与并发防重单测）
- **联调界面**：原生 HTML / CSS / Fetch 单页管理台（内置实时 HTTP 接口调用透视窗）

---

## 二、 核心数据库表设计（`sql/init.sql`）

1. **`elder_profile`（长者档案表）**：管理老人姓名、出生日期（`DATE`）、护理等级（1-自理 / 2-半失能 / 3-全失能）、家属紧急电话与在院状态；建立联合索引 `idx_elder_name_care_level (elder_name, care_level)`。
2. **`care_record`（护理服务记录表）**：记录执行护理员、护理项目（助浴、测血压、翻身护理、上门助医等）、服务时间与体征观察留痕；建立索引 `idx_care_record_elder_time (elder_id, service_time)`。
3. **`service_booking`（养老服务预约表）**：管理上门助医/营养配餐/康复理疗预约日期、时段及状态流转（0-待确认 / 1-已完成 / 2-已取消）。

---

## 三、 核心接口与工程实现亮点

### 1. `POST /api/elders` —— 新增 / 修改长者档案
- **跨层日期时区统一**：使用 `@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")` 配合全局 Jackson 东八区配置，消除前后端与数据库跨层传递时的 8 小时时区偏移问题。
- **入参防御校验**：基于 `@Valid`（`@NotBlank`、`@Min/@Max`、11 位手机号正则）+ `@RestControllerAdvice` 全局异常处理，统一拦截非法入参并返回标准 JSON 错误码。

### 2. `GET /api/elders/page` —— 多条件分页联查长者及最近一次护理记录
- **解决一对多联表分页膨胀**：使用 MySQL 8 窗口函数 `ROW_NUMBER() OVER (PARTITION BY elder_id ORDER BY service_time DESC, id DESC)` 先提取每位长者最新 1 条护理实绩，再与 `elder_profile` 进行 `LEFT JOIN`，既保留暂无护理记录的新入住老人，又彻底避免一对多关联导致分页总行数失真。
- **索引友好型动态 SQL**：MyBatis `<where><if>` 动态拼接查询条件，姓名检索采用右模糊 `LIKE CONCAT(#{elderName}, '%')`，确保命中联合索引 `idx_elder_name_care_level`。

### 3. `POST /api/bookings/confirm` —— 确认预约并自动生成护理留痕
- **本地事务原子闭环**：通过 `@Transactional(rollbackFor = Exception.class)` 将「更新预约单状态」与「写入护理服务记录」绑定在同一事务内，任一环节异常即整体回滚，杜绝账单/留痕数据不一致。
- **乐观状态排他防重**：SQL 层采用条件更新 `UPDATE service_booking SET book_status = 1 WHERE id = #{id} AND book_status = 0`，利用 InnoDB 行锁拦截多人并发重复确认。

### 4. `ServiceBookingServiceTest` —— JUnit 5 + Mockito 单元测试
- 基于“人工设计边界规格 + AI 生成骨架 + 人工断言核验”流程，覆盖 **正常预约确认、重复确认拦截、关联老人不存在异常、并发抢单返回 0 行拦截** 4 类核心场景，使用 `verify(..., never())` 确保异常分支零脏数据写入。

---

## 四、 本地快速启动

1. **初始化数据库**：启动 MySQL 8.x，执行 `sql/init.sql` 创建 `smart_eldercare` 库及初始演示数据。
2. **运行单元测试**：
   ```powershell
   mvn test
   ```
3. **启动后台服务**：
   ```powershell
   ./scripts/start-mysql.ps1
   ./scripts/start-app.ps1
   ```
4. **浏览器访问可视化管理台**：打开 `http://127.0.0.1:8080` 即可体验筛选联查、新增档案与事务确认预约。
