# 快递物流管理系统

基于领域驱动设计(DDD)的快递物流管理系统实现

## 领域模型设计

### 核心实体 (Entities)

#### 1. Package (包裹) - 核心实体
**职责**: 代表一个待配送的包裹，记录其完整生命周期

**属性**:
- `tracking_number`: 运单号（唯一标识）
- `sender`: 发件人信息
- `receiver`: 收件人信息
- `weight`: 重量
- `dimensions`: 尺寸
- `current_status`: 当前状态
- `current_location`: 当前位置
- `destination_station`: 目的网点
- `status_history`: 状态历史记录
- `planned_route`: 规划路径
- `exception_info`: 异常信息

**关键方法**:
- `update_status()`: 更新包裹状态
- `mark_exception()`: 标记异常
- `get_tracking_info()`: 获取追踪信息

#### 2. Station (站点)
**职责**: 网点或中转站，负责包裹的收发和分拣

**属性**:
- `station_id`: 站点ID
- `name`: 站点名称
- `address`: 地址
- `station_type`: 类型（网点/中转站）
- `packages`: 当前站点的包裹
- `sorting_rules`: 分拣规则

**关键方法**:
- `receive_package()`: 接收包裹
- `sort_package()`: 分拣包裹
- `add_sorting_rule()`: 添加分拣规则

#### 3. TransportTask (运输任务)
**职责**: 管理包裹的运输过程

**属性**:
- `task_id`: 任务ID
- `route`: 运输路线
- `vehicle_id`: 车辆ID
- `driver_name`: 司机姓名
- `packages`: 包裹列表
- `status`: 任务状态
- `vehicle_capacity`: 车辆容量

**关键方法**:
- `add_package()`: 添加包裹
- `start_transport()`: 开始运输
- `complete_transport()`: 完成运输
- `update_route()`: 更新路线（应对突发情况）

#### 4. DeliveryTask (派送任务)
**职责**: 管理最后一公里派送

**属性**:
- `task_id`: 任务ID
- `courier_name`: 派送员
- `delivery_area`: 派送区域
- `packages`: 包裹列表
- `delivery_attempts`: 派送尝试次数

**关键方法**:
- `add_package()`: 添加包裹
- `deliver_package()`: 执行派送
- `complete_task()`: 完成任务

#### 5. Route (运输路线)
**职责**: 定义两个站点之间的运输路径

**属性**:
- `route_id`: 路线ID
- `start_station`: 起点站
- `end_station`: 终点站
- `waypoints`: 途经站点
- `estimated_hours`: 预计时长

### 值对象 (Value Objects)

#### Address (地址)
- `province`: 省
- `city`: 市
- `district`: 区
- `detail`: 详细地址

#### Contact (联系人)
- `name`: 姓名
- `phone`: 电话
- `address`: 地址

#### StatusRecord (状态记录)
- `timestamp`: 时间戳
- `status`: 状态
- `location`: 位置
- `description`: 描述

### 枚举类型

#### PackageStatus (包裹状态)
- `REGISTERED`: 已登记
- `SORTED`: 已分拣
- `IN_TRANSIT`: 运输中
- `ARRIVED_AT_TRANSFER`: 到达中转站
- `ARRIVED_AT_DESTINATION`: 到达目的网点
- `OUT_FOR_DELIVERY`: 派送中
- `DELIVERED`: 已签收
- `EXCEPTION`: 异常

#### StationType (站点类型)
- `OUTLET`: 网点
- `TRANSFER_STATION`: 中转站

#### TaskStatus (任务状态)
- `PENDING`: 待执行
- `IN_PROGRESS`: 执行中
- `COMPLETED`: 已完成
- `CANCELLED`: 已取消

### 聚合根 (Aggregate Root)

#### LogisticsSystem (物流管理系统)
**职责**: 系统的总入口，协调所有实体和业务流程

**核心功能**:
1. **包裹管理**
   - `create_package()`: 创建包裹（客户寄件）
   - `query_package()`: 查询包裹信息

2. **路径规划**
   - `plan_route()`: 规划运输路径

3. **任务管理**
   - `create_transport_task()`: 创建运输任务
   - `create_delivery_task()`: 创建派送任务
   - `query_transport_task()`: 查询运输任务
   - `query_delivery_task()`: 查询派送任务

4. **站点和路线管理**
   - `register_station()`: 注册站点
   - `register_route()`: 注册路线

## 业务流程支持

### 主流程：包裹处理与运输调度

1. **客户寄件** → `create_package()`
2. **路径规划** → `plan_route()`
3. **包裹分拣** → `sort_package()`
4. **运输调度** → `create_transport_task()`, `start_transport()`
5. **中转分拣** → `sort_package()` (重复)
6. **派送配送** → `create_delivery_task()`, `deliver_package()`
7. **签收完成** → 状态更新为 `DELIVERED`

### 扩展流程

#### 1. 包裹分拣异常
- 通过 `mark_exception()` 标记异常
- 状态变更为 `EXCEPTION`
- 记录异常原因

#### 2. 运输路线变更
- 通过 `update_route()` 更新路线
- 记录变更原因
- 通知相关方

#### 3. 派送异常处理
- 记录派送尝试次数
- 支持多次派送
- 记录失败原因

## 系统核心能力

### 1. 包裹状态管理与追溯
```python
# 查询包裹信息
info = system.query_package(tracking_number)
# 返回：当前状态、当前位置、历史轨迹、预计到达时间等
```

### 2. 运输调度与任务管理
```python
# 查询运输任务
task_info = system.query_transport_task(task_id)
# 返回：路线详情、车辆信息、装载清单等
```

### 3. 派送任务执行支持
```python
# 查询派送任务
delivery_info = system.query_delivery_task(task_id)
# 返回：派送员、包裹列表、收件人信息、派送路线等
```

## 使用方法

### 安装依赖
```bash
# 本系统仅使用Python标准库，无需额外依赖
python --version  # 需要 Python 3.7+
```

### 运行演示
```bash
python demo.py
```

演示程序将展示：
- ✅ 完整的主流程（从寄件到签收）
- ✅ 三种扩展流程（异常处理）
- ✅ 系统核心能力演示

### 使用示例

#### 创建系统实例
```python
from domain_model import LogisticsSystem, Station, StationType, Address, Contact

system = LogisticsSystem()
```

#### 注册站点
```python
station = Station(
    "SH001", 
    "上海徐汇网点",
    Address("上海市", "上海", "徐汇区", "漕河泾开发区"),
    StationType.OUTLET
)
system.register_station(station)
```

#### 创建包裹
```python
sender = Contact("张三", "13800138000", sender_address)
receiver = Contact("李四", "13900139000", receiver_address)

package = system.create_package(
    sender, receiver,
    weight=2.5,
    dimensions=(30, 20, 15),
    origin_station=origin_station,
    destination_station=dest_station
)
```

#### 创建运输任务
```python
from domain_model import Route

route = Route("R001", start_station, end_station, estimated_hours=10)
system.register_route(route)

task = system.create_transport_task(
    route,
    vehicle_id="沪A12345",
    driver_name="王师傅",
    packages=[package]
)
task.start_transport()
```

#### 查询包裹
```python
tracking_info = system.query_package(tracking_number)
print(f"当前状态: {tracking_info['current_status']}")
print(f"当前位置: {tracking_info['current_location']}")
for record in tracking_info['history']:
    print(record)
```

## 领域模型验证

本领域模型能够支持：

### ✅ 主流程
1. 客户寄件流程
2. 运单信息录入
3. 路径规划
4. 包裹分拣
5. 运输调度
6. 多级中转
7. 派送配送
8. 签收确认

### ✅ 扩展流程
1. 包裹分拣异常（地址不清、标签损坏）
2. 运输路线变更（天气、交通等因素）
3. 派送异常处理（收件人不在、地址错误、二次派送）

### ✅ 系统能力
1. 包裹状态管理与追溯
2. 运输调度与任务管理
3. 派送任务执行支持

## 设计特点

### 1. 领域驱动设计 (DDD)
- 清晰的实体和值对象划分
- 业务逻辑封装在领域对象中
- 使用聚合根管理对象间关系

### 2. 职责分离
- 每个类有明确的职责边界
- Package 管理自身状态
- Station 负责分拣逻辑
- Task 负责任务执行

### 3. 可扩展性
- 易于添加新的站点类型
- 易于扩展路线规划算法
- 易于添加新的状态和业务规则

### 4. 可追溯性
- 完整的状态历史记录
- 每次状态变更都有时间戳和描述
- 支持全链路追踪

### 5. 异常处理
- 专门的异常状态和信息
- 支持多种异常场景
- 可记录和查询异常原因

## 文件结构

```
lab3/
├── lab3-1-1.md          # 需求文档
├── domain_model.py      # 领域模型实现
├── demo.py              # 演示程序
└── README.md            # 本文档
```

## 模型图示

```
┌─────────────────────────────────────────────────────────────┐
│                    LogisticsSystem                          │
│                   (Aggregate Root)                          │
├─────────────────────────────────────────────────────────────┤
│  - packages: Dict[str, Package]                             │
│  - stations: Dict[str, Station]                             │
│  - routes: Dict[str, Route]                                 │
│  - transport_tasks: Dict[str, TransportTask]                │
│  - delivery_tasks: Dict[str, DeliveryTask]                  │
├─────────────────────────────────────────────────────────────┤
│  + create_package()                                         │
│  + plan_route()                                             │
│  + create_transport_task()                                  │
│  + create_delivery_task()                                   │
│  + query_package()                                          │
└─────────────────────────────────────────────────────────────┘
                           │
           ┌───────────────┼───────────────┬─────────────┐
           │               │               │             │
           ▼               ▼               ▼             ▼
    ┌──────────┐   ┌──────────┐   ┌──────────┐   ┌──────────┐
    │ Package  │   │ Station  │   │Transport │   │Delivery  │
    │          │   │          │   │  Task    │   │  Task    │
    ├──────────┤   ├──────────┤   ├──────────┤   ├──────────┤
    │tracking_ │   │station_id│   │task_id   │   │task_id   │
    │number    │   │name      │   │route     │   │courier   │
    │sender    │   │packages  │   │packages  │   │packages  │
    │receiver  │   │sorting_  │   │vehicle_id│   │area      │
    │status    │   │rules     │   │driver    │   │attempts  │
    │history   │   │          │   │          │   │          │
    ├──────────┤   ├──────────┤   ├──────────┤   ├──────────┤
    │update_   │   │receive_  │   │start_    │   │deliver_  │
    │status()  │   │package() │   │transport│   │package() │
    │mark_     │   │sort_     │   │complete_ │   │complete_ │
    │exception │   │package() │   │transport│   │task()    │
    └──────────┘   └──────────┘   └──────────┘   └──────────┘
```

## 未来扩展方向

1. **成本控制模块**
   - 运输成本计算
   - 资源优化调度

2. **服务质量监控**
   - 时效性统计
   - 客户满意度评价

3. **智能调度**
   - AI路径规划
   - 动态负载均衡

4. **客户服务**
   - 实时通知
   - 客户反馈处理

## 作者
Lab3 - 快递物流管理系统
