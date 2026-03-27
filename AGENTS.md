# APS硫化排程系统 - AGENTS.md

## 项目概览

### 项目简介
本系统是轮胎制造企业的硫化排程系统（APS），负责将月度生产计划分解为可执行的每日、每班次的机台生产任务。系统采用多种设计模式，确保代码的高可维护性、高扩展性和抗需求变更能力。

### 技术栈
- **语言**: Java 8
- **框架**: Spring Boot 2.3.12.RELEASE
- **ORM**: MyBatis-Plus 3.4.2
- **API文档**: Swagger 2.9.2
- **构建工具**: Maven
- **数据库**: MySQL

### 核心业务流程
1. **数据准备阶段(S4.1)**: 加载月度计划、机台信息、模具信息等基础数据
2. **数据校验阶段(S4.2)**: 校验基础数据完整性、业务规则约束
3. **优先级排序阶段(S4.3)**: 对待排任务按优先级、需求日期等排序
4. **机台分配阶段(S4.4)**: 将任务分配到合适的机台
5. **首检均衡阶段(S4.5)**: 确保首检机台负荷均衡
6. **结果处理阶段(S4.6)**: 保存排程结果、生成工单、对接MES

## 项目结构

```
aps-lh-parent-coze1/
├── aps-lh-api/                          # API接口层
│   └── src/main/java/com/zlt/aps/lh/api/
│       ├── constant/                    # 常量定义
│       │   └── LhScheduleConstant.java  # 排程常量
│       ├── enums/                       # 枚举类
│       │   ├── ScheduleStatusEnum.java  # 排程状态枚举
│       │   ├── SkuTypeEnum.java         # SKU类型枚举
│       │   ├── PriorityEnum.java        # 优先级枚举
│       │   ├── ShiftEnum.java           # 班次枚举
│       │   ├── MouldAlternateTypeEnum.java # 模具交替类型枚举
│       │   └── CleanTypeEnum.java       # 清洗类型枚举
│       ├── dto/                         # 数据传输对象
│       │   ├── ScheduleRequestDTO.java  # 排程请求DTO
│       │   ├── ScheduleResponseDTO.java # 排程响应DTO
│       │   ├── PublishRequestDTO.java   # 发布请求DTO
│       │   └── CancelRequestDTO.java    # 取消请求DTO
│       ├── domain/                      # 领域对象
│       │   ├── entity/                  # 实体类(19个数据库表)
│       │   ├── vo/                      # 视图对象
│       │   └── model/                   # 领域模型
│       ├── strategy/                    # 策略接口
│       │   ├── ScheduleStrategy.java    # 排产策略接口
│       │   ├── MachineMatchStrategy.java # 机台匹配策略接口
│       │   ├── PriorityStrategy.java    # 优先级策略接口
│       │   ├── FirstCheckBalanceStrategy.java # 首检均衡策略接口
│       │   ├── MouldChangeBalanceStrategy.java # 换模均衡策略接口
│       │   └── CapacityCalcStrategy.java # 产能计算策略接口
│       └── event/                       # 事件定义
│           ├── ScheduleEvent.java       # 排程事件基类
│           └── ScheduleEventListener.java # 事件监听器接口
│
├── aps-lh/                              # 服务实现层
│   └── src/main/java/com/zlt/aps/lh/
│       ├── strategy/                    # 策略实现
│       │   ├── ContinueScheduleStrategy.java # 续作排产策略
│       │   ├── NewScheduleStrategy.java # 新增排产策略
│       │   ├── DefaultMachineMatchStrategy.java # 默认机台匹配策略
│       │   ├── DefaultPriorityStrategy.java # 默认优先级策略
│       │   ├── DefaultFirstCheckBalanceStrategy.java # 默认首检均衡策略
│       │   ├── DefaultMouldChangeBalanceStrategy.java # 默认换模均衡策略
│       │   └── DefaultCapacityCalcStrategy.java # 默认产能计算策略
│       ├── factory/                     # 工厂类
│       │   ├── ScheduleStrategyFactory.java # 排产策略工厂
│       │   ├── MachineMatchStrategyFactory.java # 机台匹配策略工厂
│       │   └── StrategyFactory.java     # 策略工厂基类
│       ├── engine/                      # 排程引擎
│       │   ├── AbstractScheduleProcessor.java # 抽象处理器(模板方法)
│       │   └── DefaultScheduleProcessor.java # 默认处理器
│       ├── validator/                   # 责任链校验器
│       │   ├── AbstractValidator.java   # 抽象校验器
│       │   ├── BaseDataValidator.java   # 基础数据校验器
│       │   ├── MachineStatusValidator.java # 机台状态校验器
│       │   ├── MouldValidator.java      # 模具校验器
│       │   ├── CapacityValidator.java   # 产能校验器
│       │   ├── BusinessRuleValidator.java # 业务规则校验器
│       │   └── ValidatorChain.java      # 校验链
│       ├── event/                       # 事件处理
│       │   ├── ScheduleEventPublisher.java # 事件发布器
│       │   ├── ScheduleStatusListener.java # 状态变更监听器
│       │   ├── ScheduleLogListener.java # 日志记录监听器
│       │   └── ScheduleNotificationListener.java # 通知监听器
│       ├── decorator/                   # 装饰器
│       │   ├── ScheduleServiceDecorator.java # 服务装饰器基类
│       │   ├── LoggingScheduleServiceDecorator.java # 日志装饰器
│       │   ├── PerformanceScheduleServiceDecorator.java # 性能监控装饰器
│       │   ├── TransactionScheduleServiceDecorator.java # 事务装饰器
│       │   └── CachingScheduleServiceDecorator.java # 缓存装饰器
│       ├── service/                     # 服务层
│       │   ├── LhScheduleService.java   # 排程服务接口
│       │   ├── impl/
│       │   │   └── LhScheduleServiceImpl.java # 排程服务实现
│       │   ├── LhParamsService.java     # 参数服务接口
│       │   ├── DataLoadService.java     # 数据加载服务接口
│       │   └── impl/
│       │       ├── LhParamsServiceImpl.java # 参数服务实现
│       │       └── DataLoadServiceImpl.java # 数据加载服务实现
│       ├── mapper/                      # Mapper接口
│       │   ├── LhScheduleResultMapper.java
│       │   ├── LhUnscheduledResultMapper.java
│       │   ├── LhMouldChangePlanMapper.java
│       │   ├── LhScheduleProcessLogMapper.java
│       │   ├── LhParamsMapper.java
│       │   ├── LhMachineInfoMapper.java
│       │   ├── LhMachineStatusMapper.java
│       │   ├── LhMachineSkuRelMapper.java
│       │   ├── LhMachineCapsuleRelMapper.java
│       │   ├── LhMonthPlanMapper.java
│       │   ├── LhShiftPlanMapper.java
│       │   ├── LhFirstCheckResultMapper.java
│       │   ├── LhMesInterfaceMapper.java
│       │   ├── SkuMouldRelMapper.java
│       │   ├── ProOrderSapMapper.java
│       │   ├── ProOrderWorkMapper.java
│       │   ├── ProSkuMapper.java
│       │   └── ProMouldMapper.java
│       ├── controller/                  # 控制器
│       │   └── LhScheduleController.java
│       ├── config/                      # 配置类
│       │   └── ScheduleConfig.java
│       └── util/                        # 工具类
│           ├── BatchNoGenerator.java    # 批次号生成器
│           ├── DateUtils.java           # 日期工具类
│           └── ScheduleIdGenerator.java # ID生成器
│
└── pom.xml                              # 父POM
```

## 设计模式应用

### 1. 策略模式 (Strategy Pattern)
**应用场景**: 排产策略、机台匹配策略、优先级策略等
**位置**: `com.zlt.aps.lh.strategy.*`
**说明**:
- 定义统一的策略接口
- 不同场景使用不同策略实现
- 通过工厂模式管理策略创建

### 2. 工厂模式 (Factory Pattern)
**应用场景**: 策略对象创建
**位置**: `com.zlt.aps.lh.factory.*`
**说明**:
- 统一管理策略对象的创建
- 根据配置动态选择策略
- 降低耦合度

### 3. 模板方法模式 (Template Method Pattern)
**应用场景**: 排程处理流程
**位置**: `com.zlt.aps.lh.engine.AbstractScheduleProcessor`
**说明**:
- 定义排程标准流程(S4.1-S4.6)
- 子类实现具体步骤
- 确保流程一致性

### 4. 责任链模式 (Chain of Responsibility Pattern)
**应用场景**: 数据校验
**位置**: `com.zlt.aps.lh.validator.*`
**说明**:
- 多个校验器组成校验链
- 每个校验器独立处理
- 支持动态扩展校验规则

### 5. 观察者模式 (Observer Pattern)
**应用场景**: 事件发布与监听
**位置**: `com.zlt.aps.lh.event.*`
**说明**:
- 排程状态变更时发布事件
- 多个监听器响应事件
- 解耦业务逻辑

### 6. 装饰器模式 (Decorator Pattern)
**应用场景**: 日志增强、性能监控
**位置**: `com.zlt.aps.lh.decorator.*`
**说明**:
- 动态添加功能
- 不修改原有代码
- 支持功能叠加

## 构建与测试命令

### 构建命令
```bash
# 完整构建
mvn clean install -DskipTests

# 仅编译
mvn compile

# 打包
mvn package -DskipTests
```

### 测试命令
```bash
# 运行所有测试
mvn test

# 运行指定测试类
mvn test -Dtest=LhScheduleServiceTest
```

### 代码风格检查
```bash
# 使用checkstyle检查
mvn checkstyle:check
```

## 代码风格指南

### 命名规范
- **类名**: 大驼峰命名，如 `LhScheduleService`
- **方法名**: 小驼峰命名，如 `executeSchedule`
- **常量**: 全大写下划线分隔，如 `MAX_RETRY_COUNT`
- **包名**: 全小写，如 `com.zlt.aps.lh.service`

### 注释规范
- **类注释**: 必须包含作者、日期、功能描述
- **方法注释**: 必须包含参数说明、返回值说明
- **关键逻辑**: 必须添加行内注释说明业务含义

### 代码规范
- 使用4空格缩进
- 单行代码不超过120字符
- 禁止使用内部类
- 使用Lombok简化代码
- 使用Java 8特性(Stream API, Optional等)

## 数据库表清单

### 核心业务表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_LH_SCHEDULE_RESULT | 硫化排程结果表 | LhScheduleResult |
| T_LH_UNSCHEDULED_RESULT | 硫化未排结果表 | LhUnscheduledResult |
| T_LH_MOULD_CHANGE_PLAN | 模具交替计划表 | LhMouldChangePlan |
| T_LH_SCHEDULE_PROCESS_LOG | 硫化排程日志表 | LhScheduleProcessLog |
| T_LH_PARAMS | 硫化参数配置表 | LhParams |

### 基础数据表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_LH_MACHINE_INFO | 硫化机台信息表 | LhMachineInfo |
| T_LH_MACHINE_STATUS | 机台状态表 | LhMachineStatus |
| T_LH_MACHINE_SKU_REL | 机台SKU关系表 | LhMachineSkuRel |
| T_LH_MACHINE_CAPSULE_REL | 机台胶囊关系表 | LhMachineCapsuleRel |
| T_LH_MONTH_PLAN | 月度生产计划表 | LhMonthPlan |
| T_LH_SHIFT_PLAN | 班次计划表 | LhShiftPlan |

### 关系表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_MDM_SKU_MOULD_REL | SKU与模具关系表 | SkuMouldRel |

### 生产订单表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_PRO_ORDER_SAP | SAP生产订单表 | ProOrderSap |
| T_PRO_ORDER_WORK | 生产工单表 | ProOrderWork |

### 主数据表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_PRO_SKU | SKU主数据表 | ProSku |
| T_PRO_MOULD | 模具主数据表 | ProMould |

### 接口表
| 表名 | 说明 | 实体类 |
|------|------|--------|
| T_LH_FIRST_CHECK_RESULT | 首检结果表 | LhFirstCheckResult |
| T_LH_MES_INTERFACE | MES接口数据表 | LhMesInterface |

## API接口清单

### 排程执行接口
- **POST /api/lh/schedule/execute**: 执行排程
- **POST /api/lh/schedule/publish**: 发布排程
- **POST /api/lh/schedule/cancel**: 取消排程
- **GET /api/lh/schedule/status/{scheduleId}**: 查询排程状态

## 参数配置说明

系统通过 `LhParams` 表进行参数配置，主要参数包括：

| 参数编码 | 参数名称 | 说明 |
|----------|----------|------|
| SCHEDULE_STRATEGY | 排产策略 | 续作/新增策略选择 |
| MAX_RETRY_COUNT | 最大重试次数 | MES接口重试次数 |
| SHIFT_EFFECTIVE_MINUTES | 班次有效时长 | 默认480分钟 |
| FIRST_CHECK_RATIO | 首检比例 | 首检机台分配比例 |

## 常见问题与修复

### 问题1: 策略选择错误
**定位**: `ScheduleStrategyFactory.getStrategy()`
**修复**: 检查 `SCHEDULE_STRATEGY` 参数配置

### 问题2: 校验链中断
**定位**: `ValidatorChain.validate()`
**修复**: 检查各校验器的校验逻辑和返回结果

### 问题3: 事件未触发
**定位**: `ScheduleEventPublisher`
**修复**: 确认监听器已正确注册到Spring容器

### 问题4: 日志丢失
**定位**: `LoggingScheduleServiceDecorator`
**修复**: 检查装饰器配置和日志级别

## 安全注意事项

1. **参数验证**: 所有接口入参必须验证
2. **SQL注入**: 使用MyBatis-Plus参数绑定
3. **敏感信息**: 日志中禁止输出敏感数据
4. **权限控制**: 集成若依权限框架

## 扩展指南

### 新增排产策略
1. 实现 `ScheduleStrategy` 接口
2. 在 `ScheduleStrategyFactory` 注册新策略
3. 配置 `SCHEDULE_STRATEGY` 参数

### 新增校验器
1. 继承 `AbstractValidator`
2. 实现 `doValidate()` 方法
3. 在 `ValidatorChain` 中添加校验器

### 新增事件监听器
1. 实现 `ScheduleEventListener` 接口
2. 添加 `@Component` 注解
3. 实现事件处理逻辑

## 待完成事项

- [ ] 实现各策略类的具体业务逻辑
- [ ] 实现数据加载方法完善
- [ ] 实现批次号生成规则细化
- [ ] 实现排程结果保存逻辑
- [ ] 实现MES接口对接
- [ ] 完善单元测试覆盖

## 版本历史

| 版本 | 日期 | 作者 | 说明 |
|------|------|------|------|
| 1.0.0 | 2026-03-23 | zlt | 初始版本，完成架构设计 |
