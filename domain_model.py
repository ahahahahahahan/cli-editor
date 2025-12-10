"""
快递物流管理系统 - 领域模型
实现包裹处理、运输调度和派送的核心业务逻辑
"""

from datetime import datetime
from enum import Enum
from typing import List, Optional, Dict
from dataclasses import dataclass, field


class PackageStatus(Enum):
    """包裹状态枚举"""
    REGISTERED = "已登记"
    SORTED = "已分拣"
    IN_TRANSIT = "运输中"
    ARRIVED_AT_TRANSFER = "到达中转站"
    ARRIVED_AT_DESTINATION = "到达目的网点"
    OUT_FOR_DELIVERY = "派送中"
    DELIVERED = "已签收"
    EXCEPTION = "异常"


class StationType(Enum):
    """站点类型"""
    OUTLET = "网点"
    TRANSFER_STATION = "中转站"


class TaskStatus(Enum):
    """任务状态"""
    PENDING = "待执行"
    IN_PROGRESS = "执行中"
    COMPLETED = "已完成"
    CANCELLED = "已取消"


class DeliveryExceptionType(Enum):
    """派送异常类型"""
    RECIPIENT_NOT_HOME = "收件人不在家"
    ADDRESS_ERROR = "地址错误"
    PACKAGE_DAMAGED = "包裹破损"
    RECIPIENT_REFUSED = "收件人拒收"
    CONTACT_FAILED = "联系失败"
    OTHER = "其他"


@dataclass
class DeliveryException:
    """派送异常记录"""
    timestamp: datetime
    exception_type: DeliveryExceptionType
    description: str
    handling_method: str = ""  # 处理方式：二次派送、联系客户、退回包裹等
    
    def __str__(self):
        return f"[{self.timestamp.strftime('%Y-%m-%d %H:%M')}] {self.exception_type.value}: {self.description} (处理: {self.handling_method})"


@dataclass
class Address:
    """地址信息"""
    province: str
    city: str
    district: str
    detail: str
    
    def __str__(self):
        return f"{self.province}{self.city}{self.district}{self.detail}"


@dataclass
class Contact:
    """联系人信息"""
    name: str
    phone: str
    address: Address


@dataclass
class StatusRecord:
    """状态记录"""
    timestamp: datetime
    status: PackageStatus
    location: str
    description: str = ""
    
    def __str__(self):
        return f"[{self.timestamp.strftime('%Y-%m-%d %H:%M')}] {self.location} - {self.status.value} {self.description}"


class Package:
    """包裹实体 - 核心领域对象"""
    
    def __init__(self, tracking_number: str, sender: Contact, receiver: Contact,
                 weight: float, dimensions: tuple, destination_station: 'Station'):
        self.tracking_number = tracking_number  # 运单号
        self.sender = sender  # 发件人
        self.receiver = receiver  # 收件人
        self.weight = weight  # 重量(kg)
        self.dimensions = dimensions  # 尺寸(长,宽,高 cm)
        self.destination_station = destination_station  # 目的网点
        self.current_status = PackageStatus.REGISTERED  # 当前状态
        self.current_location: Optional['Station'] = None  # 当前位置
        self.status_history: List[StatusRecord] = []  # 状态历史
        self.planned_route: List['Station'] = []  # 规划路径
        self.exception_info: Optional[str] = None  # 异常信息
        
    def update_status(self, status: PackageStatus, location: str, description: str = ""):
        """更新包裹状态"""
        self.current_status = status
        record = StatusRecord(
            timestamp=datetime.now(),
            status=status,
            location=location,
            description=description
        )
        self.status_history.append(record)
        
    def mark_exception(self, reason: str):
        """标记为异常"""
        self.current_status = PackageStatus.EXCEPTION
        self.exception_info = reason
        self.update_status(PackageStatus.EXCEPTION, 
                          self.current_location.name if self.current_location else "未知位置",
                          f"异常原因: {reason}")
        
    def get_tracking_info(self) -> Dict:
        """获取追踪信息"""
        return {
            "tracking_number": self.tracking_number,
            "current_status": self.current_status.value,
            "current_location": self.current_location.name if self.current_location else "未知",
            "receiver": f"{self.receiver.name} {self.receiver.phone}",
            "destination": str(self.receiver.address),
            "history": [str(record) for record in self.status_history],
            "exception_info": self.exception_info
        }
        
    def __str__(self):
        return f"包裹[{self.tracking_number}] - {self.current_status.value}"


class Station:
    """站点实体 - 网点或中转站"""
    
    def __init__(self, station_id: str, name: str, address: Address, 
                 station_type: StationType):
        self.station_id = station_id
        self.name = name
        self.address = address
        self.station_type = station_type
        self.packages: List[Package] = []  # 当前站点的包裹
        self.sorting_rules: Dict[str, 'Station'] = {}  # 分拣规则：目的地城市 -> 下一站
        
    def receive_package(self, package: Package):
        """接收包裹"""
        self.packages.append(package)
        package.current_location = self
        package.update_status(
            PackageStatus.ARRIVED_AT_TRANSFER if self.station_type == StationType.TRANSFER_STATION 
            else PackageStatus.ARRIVED_AT_DESTINATION,
            self.name,
            f"包裹到达{self.station_type.value}"
        )
        
    def sort_package(self, package: Package) -> Optional['Station']:
        """分拣包裹，返回下一站"""
        # 检查是否已到达目的网点
        if package.destination_station == self:
            package.update_status(PackageStatus.ARRIVED_AT_DESTINATION, self.name)
            return None
            
        # 根据目的地查找下一站
        destination_city = package.receiver.address.city
        next_station = self.sorting_rules.get(destination_city)
        
        if next_station:
            package.update_status(PackageStatus.SORTED, self.name, 
                                f"已分拣，下一站: {next_station.name}")
            self.packages.remove(package)
            return next_station
        else:
            package.mark_exception(f"无法确定目的地 {destination_city} 的下一站")
            return None
            
    def add_sorting_rule(self, destination_city: str, next_station: 'Station'):
        """添加分拣规则"""
        self.sorting_rules[destination_city] = next_station
        
    def __str__(self):
        return f"{self.station_type.value}[{self.name}] - 当前包裹数: {len(self.packages)}"


class Route:
    """运输路线"""
    
    def __init__(self, route_id: str, start_station: Station, end_station: Station,
                 waypoints: List[Station] = None, estimated_hours: float = 0):
        self.route_id = route_id
        self.start_station = start_station
        self.end_station = end_station
        self.waypoints = waypoints or []  # 途经站点
        self.estimated_hours = estimated_hours
        self.is_active = True  # 路线是否可用
        
    def get_all_stations(self) -> List[Station]:
        """获取路线上的所有站点"""
        return [self.start_station] + self.waypoints + [self.end_station]
        
    def __str__(self):
        waypoint_str = " -> ".join([s.name for s in self.waypoints]) if self.waypoints else "直达"
        return f"路线[{self.route_id}]: {self.start_station.name} -> {waypoint_str} -> {self.end_station.name}"


class TransportTask:
    """运输任务"""
    
    def __init__(self, task_id: str, route: Route, vehicle_id: str, driver_name: str):
        self.task_id = task_id
        self.route = route
        self.vehicle_id = vehicle_id
        self.driver_name = driver_name
        self.packages: List[Package] = []
        self.status = TaskStatus.PENDING
        self.created_at = datetime.now()
        self.started_at: Optional[datetime] = None
        self.completed_at: Optional[datetime] = None
        self.vehicle_capacity = 100  # 车辆容量
        
    def add_package(self, package: Package) -> bool:
        """添加包裹到运输任务"""
        if len(self.packages) >= self.vehicle_capacity:
            return False
        self.packages.append(package)
        package.update_status(PackageStatus.IN_TRANSIT, 
                            f"运输任务{self.task_id}",
                            f"司机: {self.driver_name}, 车辆: {self.vehicle_id}")
        return True
        
    def start_transport(self):
        """开始运输"""
        self.status = TaskStatus.IN_PROGRESS
        self.started_at = datetime.now()
        for package in self.packages:
            package.update_status(PackageStatus.IN_TRANSIT, 
                                self.route.start_station.name,
                                f"已装车，前往 {self.route.end_station.name}")
            
    def complete_transport(self):
        """完成运输"""
        self.status = TaskStatus.COMPLETED
        self.completed_at = datetime.now()
        # 将包裹送达目的站点
        for package in self.packages:
            self.route.end_station.receive_package(package)
        self.packages.clear()
        
    def update_route(self, new_route: Route, reason: str):
        """更新运输路线（应对突发情况）"""
        old_route = self.route
        self.route = new_route
        for package in self.packages:
            package.update_status(PackageStatus.IN_TRANSIT,
                                f"运输任务{self.task_id}",
                                f"路线变更: {reason}")
                                
    def get_task_info(self) -> Dict:
        """获取任务信息"""
        return {
            "task_id": self.task_id,
            "status": self.status.value,
            "route": str(self.route),
            "driver": self.driver_name,
            "vehicle": self.vehicle_id,
            "package_count": len(self.packages),
            "capacity": self.vehicle_capacity,
            "packages": [p.tracking_number for p in self.packages]
        }
        
    def __str__(self):
        return f"运输任务[{self.task_id}] - {self.status.value} - 包裹数: {len(self.packages)}/{self.vehicle_capacity}"


class DeliveryTask:
    """派送任务"""
    
    def __init__(self, task_id: str, courier_name: str, delivery_area: str):
        self.task_id = task_id
        self.courier_name = courier_name  # 派送员
        self.delivery_area = delivery_area  # 派送区域
        self.packages: List[Package] = []
        self.status = TaskStatus.PENDING
        self.created_at = datetime.now()
        self.delivery_attempts: Dict[str, int] = {}  # 配送尝试次数
        self.delivery_exceptions: Dict[str, List[DeliveryException]] = {}  # 派送异常记录
        self.signed_packages: Dict[str, dict] = {}  # 已签收的包裹信息
        
    def add_package(self, package: Package):
        """添加包裹到派送任务"""
        self.packages.append(package)
        package.current_location = package.destination_station
        package.update_status(PackageStatus.OUT_FOR_DELIVERY,
                            package.destination_station.name,
                            f"派送员: {self.courier_name}")
        self.delivery_attempts[package.tracking_number] = 0
        self.delivery_exceptions[package.tracking_number] = []
        
    def record_delivery_exception(self, tracking_number: str, exception_type: DeliveryExceptionType,
                                 description: str, handling_method: str = "") -> bool:
        """记录派送异常"""
        package = next((p for p in self.packages if p.tracking_number == tracking_number), None)
        if not package:
            return False
        
        exception = DeliveryException(
            timestamp=datetime.now(),
            exception_type=exception_type,
            description=description,
            handling_method=handling_method
        )
        
        self.delivery_exceptions[tracking_number].append(exception)
        self.delivery_attempts[tracking_number] += 1
        
        # 标记包裹为异常状态
        package.mark_exception(f"派送异常: {exception_type.value} - {description}")
        
        return True
        
    def deliver_package(self, tracking_number: str, success: bool, note: str = "",
                       recipient_name: str = "", recipient_phone: str = ""):
        """执行派送 - 成功签收"""
        package = next((p for p in self.packages if p.tracking_number == tracking_number), None)
        if not package:
            return False
            
        self.delivery_attempts[tracking_number] += 1
        
        if success:
            # 记录签收信息
            self.signed_packages[tracking_number] = {
                "recipient_name": recipient_name or package.receiver.name,
                "recipient_phone": recipient_phone or package.receiver.phone,
                "signed_at": datetime.now().isoformat(),
                "note": note
            }
            
            package.update_status(PackageStatus.DELIVERED,
                                package.destination_station.name,
                                f"签收成功 - 签收人: {recipient_name or package.receiver.name} {note}")
            self.packages.remove(package)
            return True
        else:
            # 派送失败，记录异常
            package.mark_exception(f"派送失败: {note} (第{self.delivery_attempts[tracking_number]}次尝试)")
            return False
            
    def complete_task(self):
        """完成派送任务"""
        self.status = TaskStatus.COMPLETED
        
    def get_task_info(self) -> Dict:
        """获取派送任务信息"""
        return {
            "task_id": self.task_id,
            "courier": self.courier_name,
            "delivery_area": self.delivery_area,
            "status": self.status.value,
            "package_count": len(self.packages),
            "packages": [
                {
                    "tracking_number": p.tracking_number,
                    "receiver": p.receiver.name,
                    "address": str(p.receiver.address),
                    "phone": p.receiver.phone,
                    "status": p.current_status.value,
                    "attempts": self.delivery_attempts.get(p.tracking_number, 0),
                    "exceptions": [str(e) for e in self.delivery_exceptions.get(p.tracking_number, [])],
                    "signed_info": self.signed_packages.get(p.tracking_number)
                }
                for p in self.packages
            ]
        }
        
    def __str__(self):
        return f"派送任务[{self.task_id}] - {self.courier_name} - {self.delivery_area} - 包裹数: {len(self.packages)}"


class LogisticsSystem:
    """物流管理系统 - 聚合根"""
    
    def __init__(self):
        self.packages: Dict[str, Package] = {}  # 所有包裹
        self.stations: Dict[str, Station] = {}  # 所有站点
        self.routes: Dict[str, Route] = {}  # 所有路线
        self.transport_tasks: Dict[str, TransportTask] = {}  # 运输任务
        self.delivery_tasks: Dict[str, DeliveryTask] = {}  # 派送任务
        self.tracking_number_counter = 1000  # 运单号计数器
        
    def register_station(self, station: Station):
        """注册站点"""
        self.stations[station.station_id] = station
        
    def register_route(self, route: Route):
        """注册路线"""
        self.routes[route.route_id] = route
        
    def create_package(self, sender: Contact, receiver: Contact, 
                      weight: float, dimensions: tuple, 
                      origin_station: Station, destination_station: Station) -> Package:
        """创建包裹（客户寄件）"""
        tracking_number = f"SF{self.tracking_number_counter:010d}"
        self.tracking_number_counter += 1
        
        package = Package(tracking_number, sender, receiver, weight, dimensions, destination_station)
        package.current_location = origin_station
        package.update_status(PackageStatus.REGISTERED, origin_station.name, "包裹已登记")
        
        # 路径规划
        route_path = self.plan_route(origin_station, destination_station)
        package.planned_route = route_path
        
        # 放入起始站点
        origin_station.packages.append(package)
        self.packages[tracking_number] = package
        
        return package
        
    def plan_route(self, origin: Station, destination: Station) -> List[Station]:
        """路径规划 - 简化版本"""
        # 简单实现：直接查找从origin到destination的路线
        for route in self.routes.values():
            if route.start_station == origin and route.end_station == destination:
                return route.get_all_stations()
            # 可以扩展为多段路线的规划
        return [origin, destination]  # 默认直达
        
    def create_transport_task(self, route: Route, vehicle_id: str, 
                             driver_name: str, packages: List[Package]) -> TransportTask:
        """创建运输任务"""
        task_id = f"TRANS{len(self.transport_tasks) + 1:06d}"
        task = TransportTask(task_id, route, vehicle_id, driver_name)
        
        for package in packages:
            task.add_package(package)
            
        self.transport_tasks[task_id] = task
        return task
        
    def create_delivery_task(self, courier_name: str, delivery_area: str,
                            packages: List[Package]) -> DeliveryTask:
        """创建派送任务"""
        task_id = f"DELIV{len(self.delivery_tasks) + 1:06d}"
        task = DeliveryTask(task_id, courier_name, delivery_area)
        
        for package in packages:
            task.add_package(package)
            
        self.delivery_tasks[task_id] = task
        return task
        
    def query_package(self, tracking_number: str) -> Optional[Dict]:
        """查询包裹信息"""
        package = self.packages.get(tracking_number)
        if package:
            return package.get_tracking_info()
        return None
        
    def query_transport_task(self, task_id: str) -> Optional[Dict]:
        """查询运输任务"""
        task = self.transport_tasks.get(task_id)
        if task:
            return task.get_task_info()
        return None
        
    def query_delivery_task(self, task_id: str) -> Optional[Dict]:
        """查询派送任务"""
        task = self.delivery_tasks.get(task_id)
        if task:
            return task.get_task_info()
        return None
