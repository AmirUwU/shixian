# 拾鲜 · 智能冰箱食材管家

拾鲜是一个面向家庭日常做饭场景的前后端分离智能管理系统。它围绕“冰箱里还有什么、哪些该先吃、今天做什么、还缺什么要买”组织功能，把冰箱库存、临期提醒、可解释的配菜推荐、菜谱、购物清单和个人口味偏好连成一条完整的数据链路。

## 功能模块

- **账户与会话**：注册、登录、JWT 身份认证、用户数据隔离。
- **工作台**：库存统计、临期与过期提醒、今日首选、推荐理由与购物摘要。
- **冰箱库存**：按批次记录数量、购买日期、到期日期，支持新增、编辑、删除、搜索与状态筛选。
- **配菜推荐**：根据库存覆盖率、临期食材优先和口味偏好计算得分，展示分项、理由与缺料；忌口食材和过期批次不参与推荐。
- **菜谱**：33 道菜谱，可按名称、分类、口味筛选；详情页按现有库存核对用料，并支持收藏和缺料加入购物清单。
- **购物清单**：手工添加、合并同食材、改数量、勾选已买、删除；支持按菜谱缺额补料，并把已买食材一键入库生成新的库存批次。
- **食材库与偏好**：系统食材只读，可维护个人自建食材；管理口味喜好与忌口清单。
- **响应式界面**：桌面侧栏、移动端底部导航与抽屉菜单，支持手机阅读和操作。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.5.7、Spring MVC、MyBatis 3.0.4、Bean Validation、JJWT |
| 数据库 | MySQL 8、InnoDB、utf8mb4 |
| 前端 | Vue 3.5、Vue Router 4、Vite 6、原生 CSS、@lucide/vue |
| 构建 | Maven 3.9、Node.js / npm |

## 目录结构

```text
shixian/
├── backend/                  Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/shixian/
│       │   ├── common/       统一响应、异常、分页、工具
│       │   ├── config/       JWT、鉴权拦截器、跨域与密码配置
│       │   ├── controller/   REST 控制器
│       │   ├── service/      业务服务与推荐引擎
│       │   ├── mapper/       MyBatis 数据访问接口
│       │   ├── entity/       数据库实体
│       │   └── dto/          请求与响应模型
│       ├── main/resources/application.yml
│       └── test/             推荐引擎单元测试
├── frontend/                 Vue 3 + Vite 单页应用
│   ├── src/
│   │   ├── api/              接口封装
│   │   ├── components/       布局与基础组件
│   │   ├── composables/      Toast、确认框
│   │   ├── router/           路由与守卫
│   │   ├── stores/           登录态、元数据
│   │   ├── styles/           全局设计变量与响应式样式
│   │   ├── utils/            格式化工具
│   │   └── views/            11 个页面
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── schema.sql            建库建表、索引与约束
│   ├── data.sql              30 种食材、33 道菜谱、步骤与用料
│   └── demo_data.sql         动态日期的演示账号与库存数据
└── .gitignore
```

## 本地运行

### 1. 准备环境

- JDK 17 或以上（开发环境为 OpenJDK 24.0.2，`pom.xml` 按 Java 17 编译）
- Maven 3.9+
- Node.js 18+ 与 npm
- MySQL 8，服务默认端口 3306

### 2. 初始化数据库

按顺序执行三个脚本，例如在项目根目录使用 `cmd`：

```bat
mysql -u root -p --default-character-set=utf8mb4 < sql\schema.sql
mysql -u root -p --default-character-set=utf8mb4 < sql\data.sql
mysql -u root -p --default-character-set=utf8mb4 < sql\demo_data.sql
```

`schema.sql` 会重建 `shixian` 中的表，请不要对含有重要数据的库直接执行。  
`data.sql` 需在新建表结构后导入；`demo_data.sql` 可单独重复执行以刷新演示数据，它会按当天日期生成演示账号 `ceshi`（密码 `ceshi123456`）及其库存、购物清单、收藏与偏好，仅用于本地课程演示。

### 3. 启动后端

默认连接 `127.0.0.1:3306/shixian`，开发账号 `root / 123456`。如果你的数据库账号或密码不同，可用环境变量覆盖：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的密码"
$env:JWT_SECRET="至少32字节的随机字符串"
cd backend
mvn spring-boot:run
```

后端地址为 `http://127.0.0.1:8080`，可访问 `GET /api/meta` 检查是否启动成功。

运行推荐引擎单元测试：

```powershell
cd backend
mvn test
```

### 4. 启动前端

另开一个终端：

```powershell
cd frontend
npm install
npm run dev
```

浏览器打开 `http://127.0.0.1:5173`。开发服务器会把 `/api` 代理到 `http://127.0.0.1:8080`；如果后端端口不同，可通过环境变量 `SHIXIAN_API_TARGET` 指定。

生产构建：

```powershell
npm run build
npm run preview
```

## 推荐评分口径

每条推荐满分 100 分，由三部分组成：

| 维度 | 分值 | 规则 |
| --- | --- | --- |
| 库存契合 | 60 | 每项用料覆盖率（可用量÷需要量）按主料权重 3、辅料权重 1 加权平均 |
| 临期优先 | 20 | 仅统计未过期且剩余天数不超过 3 天的批次；每命中一种临期食材加 10 分，单菜封顶 20 分 |
| 口味偏好 | 20 | 未设置口味时按中性基准 20 分；已设置时按命中口味数÷偏好总数×20 计分，结果保留 1 位小数 |

过期批次计入库存展示，但不计入可用量、不参与推荐；含忌口食材的菜谱直接过滤。没有匹配结果时返回空列表和提示，不调用外部模型服务。

## 提交前说明

- 数据库连接、JWT 密钥均为本地开发默认值，正式部署请使用环境变量覆盖为安全值。
- 演示脚本中的口令仅作课程演示；公开仓库不包含任何真实用户个人信息。
