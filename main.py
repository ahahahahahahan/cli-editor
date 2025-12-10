"""
FastAPI Web应用 - 快递物流管理系统
提供RESTful API接口
"""

from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from fastapi.responses import HTMLResponse, FileResponse
from pydantic import BaseModel, Field
from typing import Optional, List, Dict
from datetime import datetime
import uvicorn
import os

from domain_model import (
    LogisticsSystem, Station, StationType, Route,
    Address, Contact, Package, PackageStatus,
    DeliveryExceptionType, DeliveryException
)

# 创建FastAPI应用
app = FastAPI(
    title="快递物流管理系统",
    description="基于FastAPI的快递物流管理系统Web应用",
    version="1.0.0"
)

# 配置CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 全局物流系统实例
logistics_system = LogisticsSystem()

# ==================== Pydantic Models ====================

class AddressModel(BaseModel):
    """地址模型"""
    province: str = Field(..., description="省")
    city: str = Field(..., description="市")
    district: str = Field(..., description="区")
    detail: str = Field(..., description="详细地址")


class ContactModel(BaseModel):
    """联系人模型"""
    name: str = Field(..., description="姓名")
    phone: str = Field(..., description="电话")
    address: AddressModel


class StationModel(BaseModel):
    """站点模型"""
    station_id: str = Field(..., description="站点ID")
    name: str = Field(..., description="站点名称")
    address: AddressModel
    station_type: str = Field(..., description="站点类型: outlet/transfer")


class CreatePackageRequest(BaseModel):
    """创建包裹请求"""
    sender: ContactModel
    receiver: ContactModel
    weight: float = Field(..., gt=0, description="重量(kg)")
    length: float = Field(..., gt=0, description="长度(cm)")
    width: float = Field(..., gt=0, description="宽度(cm)")
    height: float = Field(..., gt=0, description="高度(cm)")
    origin_station_id: str = Field(..., description="起始站点ID")
    destination_station_id: str = Field(..., description="目的站点ID")


class CreateTransportTaskRequest(BaseModel):
    """创建运输任务请求"""
    route_id: str = Field(..., description="路线ID")
    vehicle_id: str = Field(..., description="车辆ID")
    driver_name: str = Field(..., description="司机姓名")
    package_tracking_numbers: List[str] = Field(..., description="包裹运单号列表")


class CreateDeliveryTaskRequest(BaseModel):
    """创建派送任务请求"""
    courier_name: str = Field(..., description="派送员姓名")
    delivery_area: str = Field(..., description="派送区域")
    package_tracking_numbers: List[str] = Field(..., description="包裹运单号列表")


class DeliverPackageRequest(BaseModel):
    """派送包裹请求"""
    success: bool = Field(..., description="是否成功")
    note: str = Field(default="", description="备注")
    recipient_name: str = Field(default="", description="签收人姓名")
    recipient_phone: str = Field(default="", description="签收人电话")


class RecordDeliveryExceptionRequest(BaseModel):
    """记录派送异常请求"""
    exception_type: str = Field(..., description="异常类型")
    description: str = Field(..., description="异常描述")
    handling_method: str = Field(default="", description="处理方式")


class UpdateRouteRequest(BaseModel):
    """更新路线请求"""
    new_route_id: str = Field(..., description="新路线ID")
    reason: str = Field(..., description="变更原因")


class CreateRouteRequest(BaseModel):
    """创建路线请求"""
    route_id: str
    start_station_id: str
    end_station_id: str
    waypoint_station_ids: List[str] = Field(default=[], description="途经站点ID列表")
    estimated_hours: float = Field(default=0, description="预计时长(小时)")


class SortingRuleRequest(BaseModel):
    """分拣规则请求"""
    destination_city: str = Field(..., description="目的地城市")
    next_station_id: str = Field(..., description="下一站ID")


# ==================== 辅助函数 ====================

def address_to_model(address: Address) -> AddressModel:
    """Address转为AddressModel"""
    return AddressModel(
        province=address.province,
        city=address.city,
        district=address.district,
        detail=address.detail
    )


def contact_to_dict(contact: Contact) -> dict:
    """Contact转为字典"""
    return {
        "name": contact.name,
        "phone": contact.phone,
        "address": {
            "province": contact.address.province,
            "city": contact.address.city,
            "district": contact.address.district,
            "detail": contact.address.detail
        }
    }


# ==================== 初始化数据 ====================

def init_system():
    """初始化系统数据"""
    # 创建一些示例站点
    stations = [
        Station("SH001", "上海徐汇网点",
                Address("上海市", "上海", "徐汇区", "漕河泾开发区"),
                StationType.OUTLET),
        Station("SH-CENTER", "上海分拣中心",
                Address("上海市", "上海", "青浦区", "物流园区A区"),
                StationType.TRANSFER_STATION),
        Station("BJ001", "北京朝阳网点",
                Address("北京市", "北京", "朝阳区", "望京SOHO"),
                StationType.OUTLET),
        Station("GZ001", "广州天河网点",
                Address("广东省", "广州", "天河区", "珠江新城"),
                StationType.OUTLET),
        Station("SZ001", "深圳南山网点",
                Address("广东省", "深圳", "南山区", "科技园"),
                StationType.OUTLET),
    ]
    
    for station in stations:
        logistics_system.register_station(station)
    
    # 设置分拣规则
    sh_outlet = logistics_system.stations["SH001"]
    sh_center = logistics_system.stations["SH-CENTER"]
    
    sh_outlet.add_sorting_rule("北京", sh_center)
    sh_outlet.add_sorting_rule("广州", sh_center)
    sh_outlet.add_sorting_rule("深圳", sh_center)
    
    sh_center.add_sorting_rule("北京", logistics_system.stations["BJ001"])
    sh_center.add_sorting_rule("广州", logistics_system.stations["GZ001"])
    sh_center.add_sorting_rule("深圳", logistics_system.stations["SZ001"])
    
    # 创建一些路线
    routes = [
        Route("R001", sh_outlet, sh_center, estimated_hours=2),
        Route("R002", sh_center, logistics_system.stations["BJ001"], estimated_hours=10),
        Route("R003", sh_center, logistics_system.stations["GZ001"], estimated_hours=8),
        Route("R004", sh_center, logistics_system.stations["SZ001"], estimated_hours=6),
    ]
    
    for route in routes:
        logistics_system.register_route(route)


# 启动时初始化
init_system()


# ==================== API路由 ====================

@app.get("/", response_class=HTMLResponse)
async def root():
    """首页 - 返回HTML页面"""
    html_file = os.path.join(os.path.dirname(__file__), "static", "index.html")
    if os.path.exists(html_file):
        with open(html_file, "r", encoding="utf-8") as f:
            return f.read()
    return """
    <html>
        <head><title>快递物流管理系统</title></head>
        <body>
            <h1>快递物流管理系统 API</h1>
            <p>访问 <a href="/docs">/docs</a> 查看API文档</p>
        </body>
    </html>
    """


@app.get("/api/health")
async def health_check():
    """健康检查"""
    return {
        "status": "healthy",
        "timestamp": datetime.now().isoformat(),
        "system": {
            "packages": len(logistics_system.packages),
            "stations": len(logistics_system.stations),
            "routes": len(logistics_system.routes),
            "transport_tasks": len(logistics_system.transport_tasks),
            "delivery_tasks": len(logistics_system.delivery_tasks)
        }
    }


# ==================== 站点管理 ====================

@app.get("/api/stations", tags=["站点管理"])
async def get_stations():
    """获取所有站点"""
    stations = []
    for station in logistics_system.stations.values():
        stations.append({
            "station_id": station.station_id,
            "name": station.name,
            "address": {
                "province": station.address.province,
                "city": station.address.city,
                "district": station.address.district,
                "detail": station.address.detail
            },
            "station_type": station.station_type.value,
            "package_count": len(station.packages)
        })
    return {"stations": stations}


@app.get("/api/stations/{station_id}", tags=["站点管理"])
async def get_station(station_id: str):
    """获取指定站点详情"""
    station = logistics_system.stations.get(station_id)
    if not station:
        raise HTTPException(status_code=404, detail="站点不存在")
    
    return {
        "station_id": station.station_id,
        "name": station.name,
        "address": {
            "province": station.address.province,
            "city": station.address.city,
            "district": station.address.district,
            "detail": station.address.detail
        },
        "station_type": station.station_type.value,
        "package_count": len(station.packages),
        "packages": [p.tracking_number for p in station.packages],
        "sorting_rules": {city: next_station.station_id 
                         for city, next_station in station.sorting_rules.items()}
    }


@app.post("/api/stations", tags=["站点管理"])
async def create_station(station: StationModel):
    """创建新站点"""
    if station.station_id in logistics_system.stations:
        raise HTTPException(status_code=400, detail="站点ID已存在")
    
    station_type = StationType.OUTLET if station.station_type == "outlet" else StationType.TRANSFER_STATION
    
    new_station = Station(
        station.station_id,
        station.name,
        Address(
            station.address.province,
            station.address.city,
            station.address.district,
            station.address.detail
        ),
        station_type
    )
    
    logistics_system.register_station(new_station)
    
    return {
        "message": "站点创建成功",
        "station_id": station.station_id
    }


@app.post("/api/stations/{station_id}/sorting-rules", tags=["站点管理"])
async def add_sorting_rule(station_id: str, rule: SortingRuleRequest):
    """添加分拣规则"""
    station = logistics_system.stations.get(station_id)
    if not station:
        raise HTTPException(status_code=404, detail="站点不存在")
    
    next_station = logistics_system.stations.get(rule.next_station_id)
    if not next_station:
        raise HTTPException(status_code=404, detail="下一站站点不存在")
    
    station.add_sorting_rule(rule.destination_city, next_station)
    
    return {
        "message": "分拣规则添加成功",
        "station_id": station_id,
        "destination_city": rule.destination_city,
        "next_station_id": rule.next_station_id
    }


# ==================== 包裹管理 ====================

@app.get("/api/packages", tags=["包裹管理"])
async def get_packages(
    status: Optional[str] = Query(None, description="按状态筛选"),
    limit: int = Query(50, le=200, description="返回数量限制")
):
    """获取包裹列表"""
    packages = []
    count = 0
    
    for package in logistics_system.packages.values():
        if status and package.current_status.value != status:
            continue
        
        packages.append({
            "tracking_number": package.tracking_number,
            "current_status": package.current_status.value,
            "current_location": package.current_location.name if package.current_location else None,
            "sender_name": package.sender.name,
            "receiver_name": package.receiver.name,
            "destination": f"{package.receiver.address.city}{package.receiver.address.district}",
            "weight": package.weight
        })
        
        count += 1
        if count >= limit:
            break
    
    return {"packages": packages, "total": len(logistics_system.packages)}


@app.get("/api/packages/{tracking_number}", tags=["包裹管理"])
async def get_package(tracking_number: str):
    """查询包裹详情"""
    info = logistics_system.query_package(tracking_number)
    if not info:
        raise HTTPException(status_code=404, detail="包裹不存在")
    return info


@app.post("/api/packages", tags=["包裹管理"])
async def create_package(request: CreatePackageRequest):
    """创建包裹（客户寄件）"""
    # 验证站点
    origin = logistics_system.stations.get(request.origin_station_id)
    destination = logistics_system.stations.get(request.destination_station_id)
    
    if not origin:
        raise HTTPException(status_code=404, detail="起始站点不存在")
    if not destination:
        raise HTTPException(status_code=404, detail="目的站点不存在")
    
    # 创建联系人
    sender = Contact(
        request.sender.name,
        request.sender.phone,
        Address(
            request.sender.address.province,
            request.sender.address.city,
            request.sender.address.district,
            request.sender.address.detail
        )
    )
    
    receiver = Contact(
        request.receiver.name,
        request.receiver.phone,
        Address(
            request.receiver.address.province,
            request.receiver.address.city,
            request.receiver.address.district,
            request.receiver.address.detail
        )
    )
    
    # 创建包裹
    package = logistics_system.create_package(
        sender, receiver,
        request.weight,
        (request.length, request.width, request.height),
        origin, destination
    )
    
    return {
        "message": "包裹创建成功",
        "tracking_number": package.tracking_number,
        "package_info": logistics_system.query_package(package.tracking_number)
    }


@app.post("/api/packages/{tracking_number}/sort", tags=["包裹管理"])
async def sort_package(tracking_number: str, station_id: str = Query(..., description="分拣站点ID")):
    """分拣包裹"""
    package = logistics_system.packages.get(tracking_number)
    if not package:
        raise HTTPException(status_code=404, detail="包裹不存在")
    
    station = logistics_system.stations.get(station_id)
    if not station:
        raise HTTPException(status_code=404, detail="站点不存在")
    
    # 确保包裹在该站点
    if package not in station.packages:
        raise HTTPException(status_code=400, detail="包裹不在该站点")
    
    next_station = station.sort_package(package)
    
    return {
        "message": "分拣完成",
        "tracking_number": tracking_number,
        "current_status": package.current_status.value,
        "next_station": next_station.name if next_station else None,
        "exception_info": package.exception_info
    }


# ==================== 路线管理 ====================

@app.get("/api/routes", tags=["路线管理"])
async def get_routes():
    """获取所有路线"""
    routes = []
    for route in logistics_system.routes.values():
        routes.append({
            "route_id": route.route_id,
            "start_station": {
                "id": route.start_station.station_id,
                "name": route.start_station.name
            },
            "end_station": {
                "id": route.end_station.station_id,
                "name": route.end_station.name
            },
            "waypoints": [{"id": s.station_id, "name": s.name} for s in route.waypoints],
            "estimated_hours": route.estimated_hours,
            "is_active": route.is_active
        })
    return {"routes": routes}


@app.post("/api/routes", tags=["路线管理"])
async def create_route(request: CreateRouteRequest):
    """创建路线"""
    if request.route_id in logistics_system.routes:
        raise HTTPException(status_code=400, detail="路线ID已存在")
    
    start_station = logistics_system.stations.get(request.start_station_id)
    end_station = logistics_system.stations.get(request.end_station_id)
    
    if not start_station:
        raise HTTPException(status_code=404, detail="起始站点不存在")
    if not end_station:
        raise HTTPException(status_code=404, detail="终点站点不存在")
    
    waypoints = []
    for waypoint_id in request.waypoint_station_ids:
        waypoint = logistics_system.stations.get(waypoint_id)
        if not waypoint:
            raise HTTPException(status_code=404, detail=f"途经站点 {waypoint_id} 不存在")
        waypoints.append(waypoint)
    
    route = Route(
        request.route_id,
        start_station,
        end_station,
        waypoints,
        request.estimated_hours
    )
    
    logistics_system.register_route(route)
    
    return {
        "message": "路线创建成功",
        "route_id": request.route_id
    }


# ==================== 运输任务管理 ====================

@app.get("/api/transport-tasks", tags=["运输任务"])
async def get_transport_tasks(status: Optional[str] = Query(None, description="按状态筛选")):
    """获取运输任务列表"""
    tasks = []
    for task in logistics_system.transport_tasks.values():
        if status and task.status.value != status:
            continue
        
        tasks.append({
            "task_id": task.task_id,
            "status": task.status.value,
            "route": str(task.route),
            "driver": task.driver_name,
            "vehicle": task.vehicle_id,
            "package_count": len(task.packages),
            "created_at": task.created_at.isoformat()
        })
    return {"tasks": tasks}


@app.get("/api/transport-tasks/{task_id}", tags=["运输任务"])
async def get_transport_task(task_id: str):
    """查询运输任务详情"""
    info = logistics_system.query_transport_task(task_id)
    if not info:
        raise HTTPException(status_code=404, detail="运输任务不存在")
    return info


@app.post("/api/transport-tasks", tags=["运输任务"])
async def create_transport_task(request: CreateTransportTaskRequest):
    """创建运输任务"""
    route = logistics_system.routes.get(request.route_id)
    if not route:
        raise HTTPException(status_code=404, detail="路线不存在")
    
    packages = []
    for tracking_number in request.package_tracking_numbers:
        package = logistics_system.packages.get(tracking_number)
        if not package:
            raise HTTPException(status_code=404, detail=f"包裹 {tracking_number} 不存在")
        packages.append(package)
    
    task = logistics_system.create_transport_task(
        route,
        request.vehicle_id,
        request.driver_name,
        packages
    )
    
    return {
        "message": "运输任务创建成功",
        "task_id": task.task_id,
        "task_info": logistics_system.query_transport_task(task.task_id)
    }


@app.post("/api/transport-tasks/{task_id}/start", tags=["运输任务"])
async def start_transport_task(task_id: str):
    """开始运输任务"""
    task = logistics_system.transport_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="运输任务不存在")
    
    task.start_transport()
    
    return {
        "message": "运输任务已启动",
        "task_id": task_id,
        "status": task.status.value
    }


@app.post("/api/transport-tasks/{task_id}/complete", tags=["运输任务"])
async def complete_transport_task(task_id: str):
    """完成运输任务"""
    task = logistics_system.transport_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="运输任务不存在")
    
    task.complete_transport()
    
    return {
        "message": "运输任务已完成",
        "task_id": task_id,
        "status": task.status.value
    }


@app.post("/api/transport-tasks/{task_id}/update-route", tags=["运输任务"])
async def update_transport_route(task_id: str, request: UpdateRouteRequest):
    """更新运输路线"""
    task = logistics_system.transport_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="运输任务不存在")
    
    new_route = logistics_system.routes.get(request.new_route_id)
    if not new_route:
        raise HTTPException(status_code=404, detail="新路线不存在")
    
    task.update_route(new_route, request.reason)
    
    return {
        "message": "路线变更成功",
        "task_id": task_id,
        "new_route": str(new_route),
        "reason": request.reason
    }


# ==================== 派送任务管理 ====================

@app.get("/api/delivery-tasks", tags=["派送任务"])
async def get_delivery_tasks(courier: Optional[str] = Query(None, description="按派送员筛选")):
    """获取派送任务列表"""
    tasks = []
    for task in logistics_system.delivery_tasks.values():
        if courier and task.courier_name != courier:
            continue
        
        tasks.append({
            "task_id": task.task_id,
            "courier": task.courier_name,
            "delivery_area": task.delivery_area,
            "status": task.status.value,
            "package_count": len(task.packages),
            "created_at": task.created_at.isoformat()
        })
    return {"tasks": tasks}


@app.get("/api/delivery-tasks/{task_id}", tags=["派送任务"])
async def get_delivery_task(task_id: str):
    """查询派送任务详情"""
    info = logistics_system.query_delivery_task(task_id)
    if not info:
        raise HTTPException(status_code=404, detail="派送任务不存在")
    return info


@app.post("/api/delivery-tasks", tags=["派送任务"])
async def create_delivery_task(request: CreateDeliveryTaskRequest):
    """创建派送任务"""
    packages = []
    for tracking_number in request.package_tracking_numbers:
        package = logistics_system.packages.get(tracking_number)
        if not package:
            raise HTTPException(status_code=404, detail=f"包裹 {tracking_number} 不存在")
        packages.append(package)
    
    task = logistics_system.create_delivery_task(
        request.courier_name,
        request.delivery_area,
        packages
    )
    
    return {
        "message": "派送任务创建成功",
        "task_id": task.task_id,
        "task_info": logistics_system.query_delivery_task(task.task_id)
    }


@app.post("/api/delivery-tasks/{task_id}/deliver/{tracking_number}", tags=["派送任务"])
async def deliver_package(task_id: str, tracking_number: str, request: DeliverPackageRequest):
    """执行派送 - 收件人签收"""
    task = logistics_system.delivery_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="派送任务不存在")
    
    result = task.deliver_package(
        tracking_number,
        request.success,
        request.note,
        request.recipient_name,
        request.recipient_phone
    )
    
    if result:
        # 派送成功
        signed_info = task.signed_packages.get(tracking_number, {})
        return {
            "message": "派送成功 - 收件人已签收",
            "tracking_number": tracking_number,
            "signed_info": signed_info
        }
    elif not request.success:
        # 派送失败但记录成功
        return {
            "message": "派送失败已记录",
            "tracking_number": tracking_number,
            "attempts": task.delivery_attempts.get(tracking_number, 0)
        }
    else:
        raise HTTPException(status_code=404, detail="包裹不在该派送任务中")


@app.post("/api/delivery-tasks/{task_id}/exception/{tracking_number}", tags=["派送任务"])
async def record_delivery_exception(task_id: str, tracking_number: str, request: RecordDeliveryExceptionRequest):
    """记录派送异常"""
    task = logistics_system.delivery_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="派送任务不存在")
    
    # 验证异常类型
    try:
        exception_type = DeliveryExceptionType[request.exception_type.upper()]
    except KeyError:
        raise HTTPException(status_code=400, detail=f"无效的异常类型: {request.exception_type}")
    
    result = task.record_delivery_exception(
        tracking_number,
        exception_type,
        request.description,
        request.handling_method
    )
    
    if result:
        package = next((p for p in task.packages if p.tracking_number == tracking_number), None)
        return {
            "message": "派送异常已记录",
            "tracking_number": tracking_number,
            "exception_type": request.exception_type,
            "handling_method": request.handling_method,
            "attempts": task.delivery_attempts.get(tracking_number, 0),
            "package_status": package.current_status.value if package else None
        }
    else:
        raise HTTPException(status_code=404, detail="包裹不在该派送任务中")


@app.post("/api/delivery-tasks/{task_id}/complete", tags=["派送任务"])
async def complete_delivery_task(task_id: str):
    """完成派送任务"""
    task = logistics_system.delivery_tasks.get(task_id)
    if not task:
        raise HTTPException(status_code=404, detail="派送任务不存在")
    
    task.complete_task()
    
    return {
        "message": "派送任务已完成",
        "task_id": task_id,
        "status": task.status.value
    }


# ==================== 统计信息 ====================

@app.get("/api/statistics", tags=["统计信息"])
async def get_statistics():
    """获取系统统计信息"""
    from collections import Counter
    
    package_status_count = Counter(p.current_status.value for p in logistics_system.packages.values())
    
    return {
        "总包裹数": len(logistics_system.packages),
        "包裹状态分布": dict(package_status_count),
        "站点数": len(logistics_system.stations),
        "路线数": len(logistics_system.routes),
        "运输任务数": len(logistics_system.transport_tasks),
        "派送任务数": len(logistics_system.delivery_tasks),
        "异常包裹数": sum(1 for p in logistics_system.packages.values() 
                        if p.current_status == PackageStatus.EXCEPTION)
    }


# ==================== 主函数 ====================

if __name__ == "__main__":
    print("🚚 快递物流管理系统 Web 应用")
    print("=" * 60)
    print("API文档: http://localhost:8000/docs")
    print("Web界面: http://localhost:8000")
    print("=" * 60)
    
    uvicorn.run(app, host="0.0.0.0", port=8000, reload=True)
