# DSP 交互式教学平台

通信工程本科课程实验项目，基于 Web 的交互式数字信号处理（DSP）教学系统。用户可通过可视化界面直观学习 DSP 核心概念：信号生成、FFT 频谱分析、FIR 滤波、采样定理和卷积运算。

## 技术栈

| 层 | 技术 | 说明 |
|---|------|------|
| 前端 | React 18 + Vite 5 + TypeScript | 交互式 DSP 演示界面 |
| 图表 | ECharts 5 | 实时波形/频谱图渲染 |
| 公式渲染 | KaTeX | LaTeX 数学公式渲染 |
| 后端 | Spring Boot 3.5 + JDK 17 + Maven | REST API + DSP 计算引擎 |
| ORM | Spring Data JPA + JDBC Template | 数据持久化双模式 |
| 种子数据 | CommandLineRunner + JdbcTemplate | 跨数据库自动初始化 |
| 开发数据库 | MySQL 8 (Docker) | Docker Compose 一键启动 |
| 分发数据库 | H2 (MySQL 兼容模式) | 内嵌数据库，零安装 |
| Java GUI | JavaFX 21 | 管理端桌面应用 |
| 桌面打包 | Tauri 2 (Rust) | 跨平台 .exe / .msi 安装包 |
| 容器化 | Docker Compose | 开发环境一键部署 |

## 项目结构

```
lab_proj/
├── .gitignore
├── docker-compose.yml                # MySQL 8 Docker 部署
├── README.md
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dsp/
│       │   ├── DspApplication.java       # 启动入口
│       │   ├── config/
│       │   │   ├── CorsConfig.java       # 跨域配置
│       │   │   └── DataInitializer.java  # 种子数据初始化 (H2)
│       │   ├── entity/                   # JPA 实体类
│       │   ├── repository/               # JPA Repository
│       │   ├── service/
│       │   │   ├── DspComputeService.java   # FFT/卷积/FIR 核心算法
│       │   │   ├── KnowledgeService.java
│       │   │   └── ExerciseService.java
│       │   └── controller/              # REST API
│       └── resources/
│           ├── application.yml          # 公共配置 (端口 8088)
│           ├── application-dev.yml      # MySQL 开发配置
│           ├── application-prod.yml     # H2 分发配置
│           └── schema.sql               # MySQL 表结构 + 种子数据
├── frontend/                         # React 前端 + Tauri 桌面壳
│   ├── package.json
│   ├── vite.config.ts                   # Vite 配置 (含 /api 代理)
│   ├── tsconfig.json
│   ├── scripts/
│   │   └── download-tauri-deps.mjs      # NSIS 工具多源下载脚本
│   ├── src/
│   │   ├── main.tsx
│   │   ├── App.tsx
│   │   ├── api.ts                       # API 封装 (dev 走代理, prod 直连)
│   │   ├── vite-env.d.ts                # Vite 类型声明
│   │   ├── index.css                    # 全局样式 (暗色主题)
│   │   ├── components/
│   │   │   ├── SignalGenerator.tsx       # 信号生成器
│   │   │   ├── FFTAnalyzer.tsx           # FFT 频谱分析
│   │   │   ├── FilterDemo.tsx            # 滤波器演示
│   │   │   ├── SamplingDemo.tsx          # 采样定理
│   │   │   └── ConvolutionDemo.tsx       # 卷积演示
│   │   └── pages/
│   │       ├── HomePage.tsx              # 首页
│   │       └── KnowledgePage.tsx         # 知识库 (KaTeX 公式)
│   └── src-tauri/                     # Tauri 打包 (Rust)
│       ├── Cargo.toml
│       ├── tauri.conf.json
│       ├── build.rs                     # 构建时复制后端 jar
│       └── src/main.rs                  # 启动后端 jar 的 Sidecar
└── gui-admin/                        # JavaFX 管理端
    ├── pom.xml
    └── src/main/java/com/dsp/admin/
        └── AdminApp.java                # JDBC 直连 + TableView CRUD
```

## 环境要求

| 工具 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | 后端 + JavaFX 运行 |
| Maven | 3.8+ | 后端构建 |
| Node.js | 18+ | 前端开发 |
| Docker Desktop | 最新版 | MySQL 开发环境 |
| Rust | 1.75+ | Tauri 打包（仅需打包时安装） |

## 快速开始

### 1. 启动 MySQL

```bash
docker compose up -d
```

MySQL 启动后，表结构和种子数据自动从 `schema.sql` 初始化。

### 2. 启动后端

```bash
cd backend && mvn spring-boot:run
```

后端运行在 `http://localhost:8088`。

### 3. 启动前端

```bash
cd frontend && npm install && npm run dev
```

浏览器打开 `http://localhost:5173`。Vite 自动将 `/api` 请求代理到后端 `localhost:8088`。

### 4. 启动 JavaFX 管理端 (可选)

```bash
cd gui-admin && mvn javafx:run
```

## 功能模块

### 交互式 DSP 演示

| 模块 | 功能 | 交互方式 |
|------|------|---------|
| 信号生成器 | 正弦/方波/三角波/锯齿波 | 滑块调频率/幅度/相位/采样率，实时波形 |
| FFT 频谱分析 | 双频叠加 + 频谱分析 | 调两个信号频率和幅度，对比时域与频域 |
| 滤波器演示 | FIR 低通/高通/带通滤波 | 选滤波器类型，调截止频率和阶数，滤波前后对比 |
| 采样定理 | Nyquist 定理直观演示 | 调信号频率和采样率，观察混叠 vs 正常采样 |
| 卷积演示 | 两序列卷积运算 | 预设/自定义序列，柱状图展示计算过程和结果 |
| 知识库 | DSP 核心概念查阅 | 分类筛选，展开查看 KaTeX 渲染的数学公式和 MATLAB 代码 |

### JavaFX 管理端

- TableView：知识点列表展示
- JDBC CRUD：`DriverManager.getConnection()` 原生 JDBC 操作数据库
- 搜索：按标题模糊搜索
- 菜单栏 + 工具栏：完整的桌面应用交互

## API 接口

### 信号处理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/signal/generate` | 生成信号数据点 |
| POST | `/api/signal/fft` | FFT 频谱分析 |
| POST | `/api/signal/filter` | FIR 滤波 |
| POST | `/api/signal/convolution` | 卷积运算 |
| GET  | `/api/signal/ping` | 健康检查 |

### 知识库

| 方法 | 路径 | 说明 |
|------|------|------|
| GET    | `/api/knowledge`                 | 获取全部知识点 |
| GET    | `/api/knowledge/{id}`            | 获取单个知识点 |
| GET    | `/api/knowledge/category/{cat}`  | 按分类筛选 |
| GET    | `/api/knowledge/search?keyword=` | 搜索知识点 |
| POST   | `/api/knowledge`                 | 新增知识点 |
| PUT    | `/api/knowledge/{id}`            | 更新知识点 |
| DELETE | `/api/knowledge/{id}`            | 删除知识点 |

### 练习题

| 方法 | 路径 | 说明 |
|------|------|------|
| GET    | `/api/exercise`                       | 获取全部题目 |
| GET    | `/api/exercise/{id}`                  | 获取单个题目 |
| GET    | `/api/exercise/difficulty/{level}`    | 按难度筛选 |
| GET    | `/api/exercise/knowledge/{knowledgeId}` | 按知识点筛选 |
| POST   | `/api/exercise`                       | 新增题目 |
| DELETE | `/api/exercise/{id}`                  | 删除题目 |

## 数据库双模式

| | 开发模式 | 分发模式 |
|---|---|---|
| 数据库 | MySQL 8 (Docker) | H2 内嵌 |
| 启动 | `docker compose up` | 无需外部依赖 |
| 配置 | `--spring.profiles.active=dev` | `--spring.profiles.active=prod` |
| 表结构 | `schema.sql` + JPA | JPA `ddl-auto: update` |
| 种子数据 | `schema.sql` INSERT 语句 | `DataInitializer.java` (启动时自动检测插入) |
| 存储 | Docker 卷 `mysql_data` | 本地文件 `./data/dsp_db.mv.db` |

切换方式：

```bash
# 开发模式 (MySQL)
java -jar backend.jar --spring.profiles.active=dev

# 分发模式 (H2)
java -jar backend.jar --spring.profiles.active=prod
```

## Tauri 桌面打包

### 通讯方式

前端 `api.ts` 根据运行环境自动切换 API 地址：

| 环境 | API 地址 | 说明 |
|------|---------|------|
| `npm run dev` | `/api` | Vite 代理到 `localhost:8088` |
| Tauri 窗口 | `http://localhost:8088/api` | WebView 直接请求后端 |

由 `import.meta.env.DEV` 自动判断，无需手动配置。

### 开发测试

```bash
# 终端 1: 启动后端
docker compose up -d
cd backend && mvn spring-boot:run

# 终端 2: 启动 Tauri 桌面窗口
cd frontend && npx tauri dev
```

### 生产打包

```bash
cd backend && mvn package -DskipTests && cd ../frontend && npx tauri build
```

打包过程中：
1. `mvn package` 编译后端 jar
2. `tauri build` 的 `build.rs` 自动将 jar 复制到 `src-tauri/resources/`
3. `beforeBuildCommand` 自动执行 `npm run build` 构建前端
4. Rust 编译 Tauri 壳，NSIS 生成安装包

打包产物：

| 产物 | 路径 | 用途 |
|------|------|------|
| 便携 exe | `src-tauri/target/release/dsp-teaching.exe` | 开发调试，直接运行 |
| NSIS 安装包 | `src-tauri/target/release/bundle/nsis/*.exe` | 分发给用户 |

> 安装后即可在任意 Windows 电脑运行，无需安装 JDK/Node/Docker（H2 内嵌数据库 + 后端 jar 自动启动）。

### NSIS 工具下载

`npx tauri build` 首次运行时会从 GitHub 下载 NSIS 打包工具。如遇网络超时，可使用多源镜像脚本：

```bash
cd frontend && node scripts/download-tauri-deps.mjs && npx tauri build
```

### 常见问题

**mvn package 报错 `Unable to rename ... .jar.original`**

jar 文件被正在运行的进程占用。关闭 `dsp-teaching.exe` 和所有 javaw 进程后重试：

```powershell
Stop-Process -Name "dsp-teaching","javaw" -Force -ErrorAction SilentlyContinue
cd backend && mvn package -DskipTests
```

## 环境变量与配置

| 配置项 | 位置 | 说明 |
|------|------|------|
| 后端端口 | `application.yml` `server.port` | 默认 8088 |
| Vite 代理 | `vite.config.ts` `server.proxy` | dev 模式 `/api` → `localhost:8088` |
| Tauri 窗口 | `tauri.conf.json` `app.windows` | 标题/尺寸/最小尺寸 |
| 打包格式 | `tauri.conf.json` `bundle.targets` | 当前 `["nsis"]` |
| 前端构建 | `tauri.conf.json` `build.beforeBuildCommand` | 打包时自动 `npm run build` |
| 后端 jar | `tauri.conf.json` `bundle.resources` | build.rs 自动复制后打包 |

## 课程报告关键信息

本项目满足以下实验要求：

- **可行性分析**：DSP 教学需求明确，技术栈成熟可靠
- **Java GUI**：JavaFX 管理端，包含 TableView / MenuBar / 对话框 / 表单等组件
- **JDBC**：管理端使用 `DriverManager.getConnection()` 原生 JDBC；`DataInitializer` 使用 `JdbcTemplate` 自动初始化种子数据
- **MySQL**：Docker Compose 部署，开发环境使用
- **React + Vite + TypeScript**：交互式前端，5 个 DSP 演示模块 + KaTeX 公式渲染
- **Docker Compose**：一键部署 MySQL
- **跨平台分发**：Tauri 2 打包 + H2 内嵌数据库 + 后端 jar 自动启动
# UJN_Java_Final_Lab
