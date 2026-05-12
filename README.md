# 生物医药 / 医疗器械流转多方查验平台 V1

本项目是一个本地可运行的 V1 版本，基于 Spring Boot + MySQL + Vue3，并通过 `ChainService` 对接 WeBASE / FISCO BCOS 或 Mock 链上存证。V1 聚焦可信流转闭环：设备登记、医院采购入库、医院间借用归还、监管查验、dataHash 校验。

## 工程结构

```text
medicalDevice/
  backend/                 Spring Boot 后端，IDEA 直接启动
  frontend/                Vue3 前端，VS Code + npm 启动
  contracts/DeviceTrace.sol 联盟链存证合约
  README.md
```

## 运行地址

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080/api`
- MySQL：`localhost:3306/medical_device_trace`
- WeBASE-Front：`http://虚拟机IP:5002/WeBASE-Front`

## MySQL 初始化

1. 确认本机或局域网 MySQL 已启动。
2. 使用 MySQL 客户端执行：

```bash
mysql -uroot -p < backend/src/main/resources/sql/init.sql
```

脚本会创建库、建表并写入演示数据。初始化数据包括管理员、监管方、2 个供应商、3 个医院、若干设备、完整采购链路、完整借用归还链路和对应 `flow_record`。

如果你已经导入过旧版数据库，不想清空业务数据，可以执行：

```bash
mysql -uroot -p < docs/sql/security_upgrade.sql
```

该脚本会新增审计日志表，并把演示账号密码升级为 BCrypt 哈希存储。

## 后端启动

在 IntelliJ IDEA 中打开 `backend` 目录，修改：

```yaml
# backend/src/main/resources/application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/medical_device_trace?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_mysql_password

chain:
  mock: true
  webaseFrontUrl: http://虚拟机IP:5002/WeBASE-Front
  groupId: 1
  userAddress: ""
  contractAddress: ""

ai:
  apiKey: ${DEEPSEEK_API_KEY:}
  baseUrl: https://api.deepseek.com
  model: deepseek-chat
```

然后直接运行主类：

```text
com.medical.device.MedicalDeviceTraceApplication
```

也可以命令行运行：

```bash
cd backend
mvn spring-boot:run
```

如果要使用右下角 AI 自动填单助手，请在 IDEA 的 Run Configuration 中添加环境变量：

```text
DEEPSEEK_API_KEY=你的 DeepSeek API Key
JWT_SECRET=长度至少 32 位的随机字符串
```

AI 训练样例保存在 `docs/ai/form-fill-training-v1.jsonl`，当前 V1 先使用 DeepSeek + 强提示词 + JSON 输出，不要求先做微调。
商用安全第一轮加固说明见 `docs/商用安全加固说明.md`。

## 前端启动

在 VS Code 中打开 `frontend` 目录：

```bash
npm install
npm run dev
```

前端统一读取：

```text
frontend/.env.development
VITE_API_BASE_URL=http://localhost:8080/api
```

不要在页面里硬编码后端地址。

## WeBASE / FISCO BCOS 配置

WeBASE-Front 和 FISCO BCOS 节点由 Ubuntu 虚拟机单独启动，后端只通过配置访问它们。Windows 后端不能把 `webaseFrontUrl` 写成 `127.0.0.1`，请填写虚拟机实际 IP。

Mock 链：

```yaml
chain:
  enabled: true
  mock: true
```

真实链：

```yaml
chain:
  enabled: true
  mock: false
  webaseFrontUrl: http://虚拟机IP:5002/WeBASE-Front
  groupId: 1
  userAddress: "你的链上用户地址"
  contractAddress: "DeviceTrace 合约地址"
```

业务代码只依赖 `ChainService`，默认启用 `MockChainService`。切换真实链后由 `RealChainService` 调用 WeBASE-Front 的 `/trans/handle`。

## 测试账号

所有演示账号密码均为 `123456`。

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 平台管理员 | `admin` | 查看全部数据，登记基础数据 |
| 监管方 | `regulator` | 只读查验 |
| 供应商 | `supplier1` | 华康医疗器械供应链有限公司 |
| 供应商 | `supplier2` | 瑞源生物医学科技有限公司 |
| 医院 | `hospitalA` | 第一人民医院 |
| 医院 | `hospitalB` | 第二中心医院 |
| 医院 | `hospitalC` | 第三康复医院 |

## 完整演示流程

1. `supplier1` 登录，在“设备管理”新增设备，生成 `DEVICE_REGISTER` 流转记录。
2. `hospitalA` 登录，在“采购管理”选择供应商设备发起采购申请。
3. `supplier1` 登录，通过采购申请。
4. `hospitalA` 登录，确认收货入库，设备 `currentOwnerOrgId` 和 `currentHolderOrgId` 都变为医院 A。
5. `hospitalB` 登录，在“借用管理”向医院 A 发起借用申请。
6. `hospitalA` 登录，审批通过并确认借出。
7. `hospitalB` 登录，确认收到并发起归还。
8. `hospitalA` 登录，确认归还，设备归属方仍为医院 A，持有方恢复为医院 A。
9. `regulator` 登录，在“监管查验”按设备编号或 txHash 查询完整流转轨迹，并校验 dataHash。

演示数据中 `MD-2026-XR-001` 已包含完整采购 + 借用归还时间线，可直接用于监管查验。

## 主要接口

- `POST /api/login`
- `GET /api/dashboard/stats`
- `GET /api/devices`
- `POST /api/devices`
- `GET /api/devices/{deviceCode}`
- `GET /api/devices/{deviceCode}/flows`
- `POST /api/purchase/apply`
- `POST /api/purchase/approve`
- `POST /api/purchase/reject`
- `POST /api/purchase/receive`
- `GET /api/purchase/list`
- `POST /api/borrow/apply`
- `POST /api/borrow/approve`
- `POST /api/borrow/reject`
- `POST /api/borrow/lend`
- `POST /api/borrow/receive`
- `POST /api/borrow/return/apply`
- `POST /api/borrow/return/confirm`
- `GET /api/borrow/list`
- `GET /api/flows`
- `GET /api/flows/byTxHash/{txHash}`
- `GET /api/flows/verify/{flowId}`
- `GET /api/organizations`
- `POST /api/ai/form-fill`

统一返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 已完成验证

- 后端测试：`mvn test` 通过。
- 前端构建：`npm run build` 通过。
- 测试覆盖完整业务状态机、非法跳步、dataHash 校验、txHash 查询和 Mock 链上存证。

## 已知限制

- V1 使用基础角色权限和 JWT，没有实现复杂组织管理后台。
- 初始化账号为本地演示密码方案，生产环境应改为强密码策略。
- 真实链调用已封装，但需要你先在 Ubuntu 虚拟机部署 FISCO BCOS、WeBASE-Front 和 `DeviceTrace` 合约，再填写配置。
- V1 预留了维修、质检、消毒、召回、报废状态和事件，但没有展开对应完整流程。
