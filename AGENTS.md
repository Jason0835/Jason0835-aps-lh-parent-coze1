# APS 硫化排程系统

## 项目概览

本项目是轮胎制造企业的高级计划排程系统（APS），专注于**硫化排程**业务模块。

### 技术栈
- **语言**: Java 8
- **框架**: Spring Boot + MyBatis
- **构建工具**: Maven
- **API文档**: Swagger

### 项目结构
```
├── aps-lh-api/           # 接口模块 - 实体类、API定义
│   └── src/main/java/com/zlt/aps/lh/api/domain/entity/
├── aps-lh/               # 主服务模块
│   └── src/main/java/com/zlt/aps/
│       ├── ApsLhApplication.java    # 主启动类
│       └── lh/
│           ├── controller/          # 控制器层
│           ├── service/             # 服务层
│           ├── mapper/              # 数据访问层
│           ├── engine/              # 排程引擎
│           └── handle/              # 业务处理器
├── doc/                  # 业务文档
│   ├── 硫化排程需求描述.txt
│   ├── 硫化排程流程梳理.md
│   ├── 硫化排程实体类.txt
│   ├── Java编程规范-代码规范.md
│   └── 硫化排程流程图/            # 流程图（11张PNG）
└── pom.xml               # 父POM
```

## 业务流程

硫化排程分为 **6 大核心模块**，按顺序执行：

```
开始 → S4.1 前置校验与数据清理 → S4.2 基础数据初始化 → S4.3 排程调整与SKU归集 
    → S4.4 续作规格排产 → S4.5 新增规格排产 → S4.6 结果校验与发布保存 → 结束
```

### 模块说明

| 模块 | 功能 |
|------|------|
| S4.1 | 前置校验与数据清理 - 防止重复排程、清理历史脏数据 |
| S4.2 | 基础数据初始化 - 加载并校验排程所需的所有基础数据 |
| S4.3 | 排程调整与SKU归集 - 基于前日排程修正产量，按结构归集SKU |
| S4.4 | 续作规格排产 - 对前日延续的SKU进行产能分配 |
| S4.5 | 新增规格排产 - 对新SKU进行优先级排序、机台匹配 |
| S4.6 | 结果校验与发布保存 - 最终校验并保存排程结果 |

## 核心实体类

项目包含 19 个数据库表对应的实体类：

1. `LhScheduleResult` - 硫化排程结果表
2. `LhUnscheduledResult` - 硫化未排结果表
3. `LhMouldChangePlan` - 模具交替计划表
4. `LhScheduleProcessLog` - 硫化排程日志表
5. `MonthPlanProdFinal` - 月生产计划表
6. `WorkCalendar` - 工作日历表
7. `SkuLhCapacity` - SKU日硫化产能表
8. `LhParams` - 硫化参数表
9. `DevicePlanShut` - 设备计划停机表
10. `SkuMouldRel` - SKU与模具关系表
11. `LhMachineInfo` - 硫化机台信息表
12. `LhCleaningPlan` - 模具清洗计划表
13. `MonthSurplus` - 月底计划余量表
14. `LhShiftFinishQty` - 硫化排程各班次完成量表
15. `MaterialInfo` - 物料信息表
16. `LhMachineOnlineInfo` - MES硫化在机信息表
17. `LhSpecifyMachine` - 硫化定点机台信息表
18. `LhRepairCapsule` - 硫化机胶囊已使用次数表
19. `DevMaintenancePlan` - 设备保养（精度）计划表

## 构建与运行

### 构建项目
```bash
mvn clean install -DskipTests
```

### 运行项目
```bash
java -jar aps-lh/target/aps-lh-1.0.0-SNAPSHOT.jar --server.port=5000
```

### 访问API文档
- Swagger UI: http://localhost:5000/swagger-ui/index.html
- Doc HTML: http://localhost:5000/doc.html

## 业务约束

硫化排程需要考虑的主要约束条件：

1. **可用硫化机** - 硫化机的基本信息、状态以及可用数量
2. **可用模具数** - 模具台账、SKU与模具关系、模具可用状态
3. **换模能力** - 每日换模15台，早班最多8台，中班最多7台
4. **首检要求** - 换模首检1小时，结构新增首检8小时
5. **设备计划停机** - 预防性维护、设备精度、计划性维修
6. **模具清洗计划** - 干冰清洗、喷砂清洗
7. **胎胚库存** - 胎胚可供硫化时长约束
8. **工作日历** - 按工序维护工作日历，到班次

## 文档路径

| 文档 | 路径 |
|------|------|
| 需求描述 | `doc/硫化排程需求描述.txt` |
| 流程梳理 | `doc/硫化排程流程梳理.md` |
| 实体类定义 | `doc/硫化排程实体类.txt` |
| 代码规范 | `doc/Java编程规范-代码规范.md` |
| 流程图 | `doc/硫化排程流程图/` |

## 注意事项

- 本项目基于 Java 8，需要 JDK 8 或更高版本
- 项目使用 Lombok，IDE 需要安装 Lombok 插件
- 实际运行需要配置数据库连接（MySQL）
