# ChipFlow

**ChipFlow** 是一个面向芯片制造场景的智能运营管理平台，采用前后端分离架构，围绕产品、工艺、生产和设备等业务提供统一管理，并通过物联网接入实现设备数据采集与运行状态监控。

项目由 Vue 3 前端、Spring Boot 后端和 Java 设备模拟器组成。

## 核心功能

| 模块 | 功能说明 |
| --- | --- |
| 数据仪表盘 | 生产运营数据统计与可视化 |
| 芯片管理 | 芯片信息维护 |
| 产品管理 | 产品信息管理 |
| 工艺路线 | 工艺路线、版本及工序管理 |
| 生产管理 | 生产批次、生产报表及操作任务管理 |
| 工单管理 | 生产工单管理 |
| 设备管理 | 设备信息维护，支持自动注册华为云 IoTDA 设备 |
| 设备监控 | 设备在线状态、实时遥测、历史趋势及异常告警 |
| AI 助手 | 基于 Spring AI 接入 DeepSeek，提供智能对话及辅助数据查询 |
| 用户管理 | 用户管理与基于角色的页面访问控制 |

## 技术栈

**前端：** Vue 3、Vite、Element Plus、ECharts、Pinia、Axios、Vue Router

**后端：** Java 17、Spring Boot 3.4.5、MyBatis、Spring AI、Maven

**数据与外部服务：** MySQL、Flyway、Huawei Cloud IoTDA、MQTT/MQTTS、DeepSeek API

## 系统架构

```mermaid
flowchart TD
    USER["用户浏览器"] --> WEB["Vue 3 前端"]
    WEB -->|"REST API / HTTP"| SERVER["Spring Boot 后端"]
    SERVER --> DB[("MySQL")]
    SERVER -->|"Spring AI"| AI["DeepSeek API"]
    SIM["Java 设备模拟器"] -->|"MQTTS"| IOT["华为云 IoTDA"]
    IOT -->|"设备属性 HTTP 转发"| HOOK["IoTDA Webhook"]
    HOOK --> SERVER
    SERVER <-->|"IoTDA Java SDK：设备注册与管理"| IOT
```

设备数据链路：

1. Java 模拟设备通过 MQTTS 连接华为云 IoTDA。
2. 模拟设备按照物模型上报设备属性。
3. IoTDA 根据设备属性上报规则，将数据转发至后端 Webhook。
4. 后端校验请求、解析数据并持久化。
5. 前端调用监控接口，展示设备状态、实时数据、历史曲线和告警信息。

## 项目结构

```text
chipflow11/
├── chipflow-server/                 # Spring Boot 后端服务
│   └── src/main/
│       ├── java/                    # Controller、Service、Mapper 等
│       └── resources/
│           ├── application.properties
│           └── db/migration/        # Flyway 数据库迁移脚本
├── chipflow-web/                    # Vue 3 前端
│   └── src/
│       ├── api/                     # 后端 API 封装
│       ├── components/              # 公共组件
│       ├── layout/                  # 页面布局
│       ├── router/                  # 路由与访问控制
│       └── views/                   # 业务页面
├── chipflow-device-simulator/       # Java IoT 设备模拟器
└── README.md
```

## 环境要求

- JDK 17
- Node.js 与 npm
- MySQL
- Maven（也可使用后端模块自带的 Maven Wrapper）
- 华为云 IoTDA（使用设备注册、MQTT 上报和监控功能时需要）
- DeepSeek API Key（使用 AI 助手时需要）

## 快速启动

### 1. 克隆项目

```bash
git clone https://github.com/KnightChenZJ/chipflow11.git
cd chipflow11
```

### 2. 创建数据库

```sql
CREATE DATABASE chipflow_mes
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

后端使用 Flyway 管理数据库版本。启动时会根据项目迁移脚本执行数据库初始化与升级；已经应用的迁移无需重复手动执行。

### 3. 配置后端环境变量

后端默认使用 8080 端口。至少根据本地环境配置以下变量：

| 环境变量 | 用途 |
| --- | --- |
| `DB_USERNAME` | MySQL 用户名 |
| `DB_PASSWORD` | MySQL 密码 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key |
| `IOTDA_WEBHOOK_TOKEN` | IoTDA 转发请求校验 Token，须与云端规则配置一致 |

Windows PowerShell 示例：

```powershell
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
$env:DEEPSEEK_API_KEY = "your_deepseek_api_key"
$env:IOTDA_WEBHOOK_TOKEN = "your_webhook_token"
```

如需启用 IoTDA 应用侧自动注册，还需根据华为云控制台配置以下变量：

| 环境变量 | 用途 |
| --- | --- |
| `IOTDA_ENABLED` | 是否启用 IoTDA 应用侧集成 |
| `HUAWEICLOUD_SDK_AK` | 华为云访问密钥 AK |
| `HUAWEICLOUD_SDK_SK` | 华为云秘密访问密钥 SK |
| `HUAWEICLOUD_PROJECT_ID` | IoTDA 所在区域的 Project ID |
| `HUAWEICLOUD_REGION_ID` | 区域 ID，例如 `cn-north-4` |
| `HUAWEICLOUD_IOTDA_ENDPOINT` | IoTDA 应用侧 API Endpoint |
| `HUAWEICLOUD_IOTDA_PRODUCT_ID` | 已创建的 IoTDA 产品 ID |
| `HUAWEICLOUD_IOTDA_APP_ID` | 对应资源空间需要的 App ID |
| `HUAWEICLOUD_IOTDA_DERIVED_AUTH` | SDK 认证方式配置，按实例要求设置 |

请使用自己的华为云账号、区域和 IAM 配置，不要复制他人的 AK、SK、Project ID 或设备密钥。

### 4. 启动后端

Windows：

```powershell
cd chipflow-server
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
cd chipflow-server
./mvnw spring-boot:run
```

后端地址：`http://localhost:8080`

### 5. 启动前端

在新的终端窗口执行：

```bash
cd chipflow-web
npm install
npm run dev
```

前端地址：`http://localhost:5173`

开发环境下，Vite 会将 `/api` 请求代理至 `http://localhost:8080`。

### 6. 启动设备模拟器（可选）

设备模拟器位于 `chipflow-device-simulator` 模块。使用 IDE 打开该 Maven 模块，配置以下环境变量后运行 `EquipmentSimulator`：

| 环境变量 | 用途 |
| --- | --- |
| `IOTDA_SERVER_URI` | IoTDA 设备侧 MQTT/MQTTS 接入地址 |
| `IOTDA_DEVICE_ID` | 已在 IoTDA 注册的设备 ID |
| `IOTDA_DEVICE_SECRET` | 对应设备的认证密钥 |

每台模拟设备都应使用与其 IoTDA 设备记录匹配的设备 ID 和 Device Secret。

## 华为云 IoTDA 接入

ChipFlow 已集成华为云 IoTDA，实现设备自动注册、模拟设备接入、数据转发与监控展示。

### 物模型属性

当前模拟设备上报的主要属性：

| 属性 | 含义 | 数据类型 |
| --- | --- | --- |
| `temperature` | 设备温度 | Decimal |
| `vibration` | 设备振动值 | Decimal |
| `rpm` | 设备转速 | Integer |
| `runningState` | 设备运行状态 | String |
| `alarmCode` | 告警代码 | Integer |

### 接入流程

1. 在 IoTDA 中创建产品并配置对应物模型。
2. 在 ChipFlow 设备管理中创建设备，并按需自动注册到 IoTDA。
3. 使用设备模拟器通过 MQTTS 上报属性数据。
4. 配置 IoTDA 设备属性上报规则，将数据推送至后端 Webhook。
5. 后端校验推送请求并保存遥测数据。
6. 前端设备监控页面展示在线状态、实时属性、历史趋势和异常告警。

### 主要监控接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/iot/overview` | 监控概览 |
| GET | `/api/iot/equipments` | 设备监控列表 |
| GET | `/api/iot/equipments/{id}/latest` | 指定设备最新数据 |
| GET | `/api/iot/equipments/{id}/history` | 指定设备历史数据 |
| GET | `/api/iot/alarms` | 告警列表 |
| POST | `/api/internal/iotda/events` | 接收 IoTDA 设备数据转发事件 |

业务接口需要通过系统登录认证。内部 Webhook 使用独立的 Token 签名校验，不应作为普通公开业务接口使用。

本地联调可使用临时公网隧道转发 Webhook。正式部署应使用稳定且可从 IoTDA 访问的 HTTPS 地址，并妥善保护 Token 与云端访问密钥。

## 安全说明

- 不要将 AK、SK、DeepSeek API Key、Webhook Token 或 Device Secret 提交到 Git。
- 本地开发使用环境变量或 IDE Run Configuration 保存敏感配置。
- 对外部署时应启用 HTTPS，并限制不必要的公网访问。
- 设备密钥应按设备分别管理；创建时返回的密钥应及时安全保存。

## 后续规划

- 完善真实物理设备接入与设备运行稳定性验证。
- 持续完善设备异常处理和告警管理。
- 完善自动化测试、部署文档与生产环境配置。
- 持续优化生产业务模块和可视化体验。

## License

当前仓库尚未声明开源许可证。未经仓库所有者另行授权，请勿将本项目视为已授予特定开源许可。

