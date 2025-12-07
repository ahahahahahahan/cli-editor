"""
快递物流管理系统 - 示例程序
演示主流程、扩展流程和系统核心能力
"""

from domain_model import (
    LogisticsSystem, Station, StationType, Route,
    Address, Contact, PackageStatus
)
import time


def print_section(title: str):
    """打印章节标题"""
    print("\n" + "=" * 60)
    print(f"  {title}")
    print("=" * 60)


def print_package_tracking(system: LogisticsSystem, tracking_number: str):
    """打印包裹追踪信息"""
    info = system.query_package(tracking_number)
    if info:
        print(f"\n📦 包裹追踪信息 [{tracking_number}]")
        print(f"   当前状态: {info['current_status']}")
        print(f"   当前位置: {info['current_location']}")
        print(f"   收件人: {info['receiver']}")
        print(f"   目的地: {info['destination']}")
        if info['exception_info']:
            print(f"   ⚠️  异常信息: {info['exception_info']}")
        print(f"\n   📍 历史轨迹:")
        for record in info['history']:
            print(f"      {record}")


def demo_main_flow():
    """演示主流程：包裹处理与运输调度"""
    print_section("主流程演示：包裹处理与运输调度")
    
    # 初始化系统
    system = LogisticsSystem()
    
    # 1. 创建站点网络
    print("\n1️⃣  初始化站点网络...")
    
    # 上海网点
    shanghai_outlet = Station(
        "SH001", "上海徐汇网点",
        Address("上海市", "上海", "徐汇区", "漕河泾开发区"),
        StationType.OUTLET
    )
    
    # 上海分拣中心
    shanghai_center = Station(
        "SH-CENTER", "上海分拣中心",
        Address("上海市", "上海", "青浦区", "物流园区A区"),
        StationType.TRANSFER_STATION
    )
    
    # 杨浦中转站
    yangpu_transfer = Station(
        "SH-YP", "杨浦中转站",
        Address("上海市", "上海", "杨浦区", "物流中转站"),
        StationType.TRANSFER_STATION
    )
    
    # 北京网点
    beijing_outlet = Station(
        "BJ001", "北京朝阳网点",
        Address("北京市", "北京", "朝阳区", "望京SOHO"),
        StationType.OUTLET
    )
    
    # 注册站点
    for station in [shanghai_outlet, shanghai_center, yangpu_transfer, beijing_outlet]:
        system.register_station(station)
        print(f"   ✓ {station}")
    
    # 设置分拣规则
    shanghai_outlet.add_sorting_rule("北京", shanghai_center)
    shanghai_center.add_sorting_rule("北京", beijing_outlet)
    yangpu_transfer.add_sorting_rule("北京", beijing_outlet)
    
    # 2. 客户寄件
    print("\n2️⃣  客户在网点寄送包裹...")
    
    sender = Contact(
        "张三",
        "13800138000",
        Address("上海市", "上海", "徐汇区", "田林路123号")
    )
    
    receiver = Contact(
        "李四",
        "13900139000",
        Address("北京市", "北京", "朝阳区", "望京街道88号")
    )
    
    # 创建包裹
    package = system.create_package(
        sender, receiver,
        weight=2.5,
        dimensions=(30, 20, 15),
        origin_station=shanghai_outlet,
        destination_station=beijing_outlet
    )
    
    print(f"   ✓ 包裹已登记，运单号: {package.tracking_number}")
    print(f"   ✓ 重量: {package.weight}kg")
    print(f"   ✓ 尺寸: {package.dimensions}")
    print(f"   ✓ 目的地: {receiver.address}")
    
    # 3. 路径规划
    print("\n3️⃣  系统进行路径规划...")
    route1 = Route("R001", shanghai_outlet, shanghai_center, estimated_hours=2)
    route2 = Route("R002", shanghai_center, beijing_outlet, estimated_hours=10)
    system.register_route(route1)
    system.register_route(route2)
    
    print(f"   ✓ {route1}")
    print(f"   ✓ {route2}")
    
    # 4. 分拣
    print("\n4️⃣  网点进行分拣...")
    next_station = shanghai_outlet.sort_package(package)
    print(f"   ✓ 包裹已分拣，下一站: {next_station.name}")
    
    # 5. 创建运输任务
    print("\n5️⃣  运输调度员安排运输任务...")
    transport_task1 = system.create_transport_task(
        route1,
        vehicle_id="沪A12345",
        driver_name="王师傅",
        packages=[package]
    )
    print(f"   ✓ {transport_task1}")
    print(f"   ✓ 司机: {transport_task1.driver_name}")
    print(f"   ✓ 车辆: {transport_task1.vehicle_id}")
    
    # 6. 开始运输
    print("\n6️⃣  司机开始运输...")
    transport_task1.start_transport()
    print(f"   ✓ 运输任务已启动")
    print(f"   ✓ 从 {route1.start_station.name} 前往 {route1.end_station.name}")
    
    # 模拟运输时间
    time.sleep(0.5)
    
    # 7. 到达中转站
    print("\n7️⃣  包裹到达中转站...")
    transport_task1.complete_transport()
    print(f"   ✓ 运输任务完成，包裹已到达 {shanghai_center.name}")
    
    # 7.1 中转站分拣
    print("\n   7.1 中转站进行二次分拣...")
    next_station = shanghai_center.sort_package(package)
    print(f"       ✓ 包裹已分拣，最终目的地: {next_station.name}")
    
    # 创建第二段运输任务
    transport_task2 = system.create_transport_task(
        route2,
        vehicle_id="京B67890",
        driver_name="赵师傅",
        packages=[package]
    )
    transport_task2.start_transport()
    print(f"       ✓ 创建长途运输任务: {transport_task2.task_id}")
    
    time.sleep(0.5)
    
    # 到达目的网点
    transport_task2.complete_transport()
    print(f"       ✓ 包裹已到达目的网点: {beijing_outlet.name}")
    
    # 7.2 目的网点派送
    print("\n   7.2 分配给派送员进行最后一公里配送...")
    delivery_task = system.create_delivery_task(
        courier_name="孙快递",
        delivery_area="朝阳区望京片区",
        packages=[package]
    )
    print(f"       ✓ {delivery_task}")
    
    # 8. 签收
    print("\n8️⃣  收件人签收...")
    delivery_task.deliver_package(package.tracking_number, success=True, note="本人签收")
    delivery_task.complete_task()
    print(f"   ✓ 包裹已签收，流程完成")
    
    # 显示完整追踪信息
    print_package_tracking(system, package.tracking_number)
    
    return system, package


def demo_exception_flow_1(system: LogisticsSystem):
    """演示扩展流程1：包裹分拣异常"""
    print_section("扩展流程1：包裹分拣异常")
    
    print("\n场景：包裹地址不清晰，无法确定下一站")
    
    # 创建一个地址不清晰的包裹
    sender = Contact(
        "客户A",
        "13111111111",
        Address("上海市", "上海", "浦东新区", "张江高科")
    )
    
    receiver = Contact(
        "客户B",
        "13222222222",
        Address("XX省", "XX市", "XX区", "某某街道")  # 地址不清晰
    )
    
    shanghai_outlet = system.stations["SH001"]
    
    # 创建未知目的地的包裹
    unknown_station = Station(
        "UNKNOWN", "未知网点",
        Address("XX省", "XX市", "XX区", "未知"),
        StationType.OUTLET
    )
    
    package = system.create_package(
        sender, receiver,
        weight=1.0,
        dimensions=(20, 15, 10),
        origin_station=shanghai_outlet,
        destination_station=unknown_station
    )
    
    print(f"\n✓ 创建包裹: {package.tracking_number}")
    print(f"✓ 目的地: {receiver.address} (地址不清晰)")
    
    # 尝试分拣
    print("\n⚠️  尝试分拣...")
    shanghai_center = system.stations["SH-CENTER"]
    shanghai_center.receive_package(package)
    next_station = shanghai_center.sort_package(package)
    
    if not next_station:
        print(f"❌ 分拣失败！包裹已标记为异常状态")
        print(f"   原因: {package.exception_info}")
        print(f"   需要: 联系发件人确认地址或重新核对包裹信息")
    
    # 显示追踪信息
    print_package_tracking(system, package.tracking_number)


def demo_exception_flow_2(system: LogisticsSystem):
    """演示扩展流程2：运输路线变更"""
    print_section("扩展流程2：运输路线变更")
    
    print("\n场景：因天气原因，原定路线需要调整")
    
    # 创建包裹
    sender = Contact("商家C", "13333333333",
                    Address("上海市", "上海", "普陀区", "某某大厦"))
    receiver = Contact("客户D", "13444444444",
                      Address("北京市", "北京", "海淀区", "中关村"))
    
    shanghai_outlet = system.stations["SH001"]
    beijing_outlet = system.stations["BJ001"]
    
    package = system.create_package(
        sender, receiver,
        weight=3.0,
        dimensions=(40, 30, 20),
        origin_station=shanghai_outlet,
        destination_station=beijing_outlet
    )
    
    print(f"\n✓ 创建包裹: {package.tracking_number}")
    
    # 分拣并创建运输任务
    shanghai_center = system.stations["SH-CENTER"]
    shanghai_outlet.sort_package(package)
    
    original_route = Route("R003", shanghai_center, beijing_outlet, 
                          estimated_hours=10)
    system.register_route(original_route)
    
    transport_task = system.create_transport_task(
        original_route,
        vehicle_id="沪C11111",
        driver_name="钱师傅",
        packages=[package]
    )
    
    transport_task.start_transport()
    print(f"\n✓ 运输任务已启动: {transport_task.task_id}")
    print(f"✓ 原定路线: {original_route}")
    
    # 模拟路线变更
    print("\n⚠️  突发情况：高速公路因大雾封闭")
    
    yangpu_transfer = system.stations["SH-YP"]
    alternative_route = Route(
        "R003-ALT",
        shanghai_center,
        beijing_outlet,
        waypoints=[yangpu_transfer],  # 改为途经杨浦中转站
        estimated_hours=12
    )
    system.register_route(alternative_route)
    
    transport_task.update_route(alternative_route, "高速封闭，绕行杨浦中转站")
    print(f"\n✓ 路线已变更: {alternative_route}")
    print(f"✓ 预计延迟: {alternative_route.estimated_hours - original_route.estimated_hours}小时")
    
    # 显示追踪信息
    print_package_tracking(system, package.tracking_number)


def demo_exception_flow_3(system: LogisticsSystem):
    """演示扩展流程3：派送异常处理"""
    print_section("扩展流程3：派送异常处理")
    
    print("\n场景：收件人不在家，需要二次派送")
    
    # 创建包裹
    sender = Contact("电商E", "13555555555",
                    Address("广州市", "广州", "天河区", "天河路"))
    receiver = Contact("客户F", "13666666666",
                      Address("上海市", "上海", "杨浦区", "五角场"))
    
    shanghai_outlet = system.stations["SH001"]
    yangpu_outlet = Station(
        "SH-YP-OUT", "杨浦网点",
        Address("上海市", "上海", "杨浦区", "五角场"),
        StationType.OUTLET
    )
    system.register_station(yangpu_outlet)
    
    package = system.create_package(
        sender, receiver,
        weight=1.5,
        dimensions=(25, 20, 15),
        origin_station=shanghai_outlet,
        destination_station=yangpu_outlet
    )
    
    print(f"\n✓ 创建包裹: {package.tracking_number}")
    
    # 模拟包裹已到达目的网点
    yangpu_outlet.receive_package(package)
    
    # 创建派送任务
    delivery_task = system.create_delivery_task(
        courier_name="周派送",
        delivery_area="杨浦区五角场片区",
        packages=[package]
    )
    
    print(f"\n✓ 派送任务已创建: {delivery_task.task_id}")
    print(f"✓ 派送员: {delivery_task.courier_name}")
    
    # 第一次派送失败
    print("\n⚠️  第一次派送尝试...")
    delivery_task.deliver_package(
        package.tracking_number,
        success=False,
        note="收件人不在家，已联系收件人"
    )
    print(f"❌ 派送失败：收件人不在家")
    
    # 第二次派送成功
    print("\n✓ 第二次派送尝试...")
    delivery_task.deliver_package(
        package.tracking_number,
        success=True,
        note="收件人本人签收"
    )
    print(f"✓ 派送成功！")
    
    delivery_task.complete_task()
    
    # 显示追踪信息
    print_package_tracking(system, package.tracking_number)


def demo_system_capabilities(system: LogisticsSystem):
    """演示系统核心能力"""
    print_section("系统核心能力演示")
    
    # 1. 包裹状态管理与追溯
    print("\n1️⃣  包裹状态管理与追溯")
    print("   示例：客户输入运单号，查询包裹信息")
    
    # 创建一个示例包裹
    sender = Contact("商家G", "13777777777",
                    Address("深圳市", "深圳", "南山区", "科技园"))
    receiver = Contact("客户H", "13888888888",
                      Address("上海市", "上海", "徐汇区", "漕河泾"))
    
    shanghai_outlet = system.stations["SH001"]
    
    package = system.create_package(
        sender, receiver,
        weight=2.0,
        dimensions=(30, 25, 15),
        origin_station=shanghai_outlet,
        destination_station=shanghai_outlet
    )
    
    # 模拟包裹经过多个状态
    shanghai_center = system.stations["SH-CENTER"]
    next_station = shanghai_outlet.sort_package(package)
    
    route = Route("R-LOCAL", shanghai_outlet, shanghai_center, estimated_hours=1)
    system.register_route(route)
    
    task = system.create_transport_task(route, "沪D88888", "吴师傅", [package])
    task.start_transport()
    
    print(f"\n   查询结果：")
    print_package_tracking(system, package.tracking_number)
    
    # 2. 运输调度与任务管理
    print("\n\n2️⃣  运输调度与任务管理")
    print("   示例：司机查看运输任务详情")
    
    task_info = system.query_transport_task(task.task_id)
    print(f"\n   任务ID: {task_info['task_id']}")
    print(f"   状态: {task_info['status']}")
    print(f"   路线: {task_info['route']}")
    print(f"   司机: {task_info['driver']}")
    print(f"   车辆: {task_info['vehicle']}")
    print(f"   装载情况: {task_info['package_count']}/{task_info['capacity']} 件")
    print(f"   包裹列表: {', '.join(task_info['packages'])}")
    
    # 3. 派送任务执行支持
    print("\n\n3️⃣  派送任务执行支持")
    print("   示例：派送员查看派送任务队列")
    
    # 完成运输，创建派送任务
    task.complete_transport()
    
    delivery_task = system.create_delivery_task(
        courier_name="郑派送",
        delivery_area="徐汇区漕河泾片区",
        packages=[package]
    )
    
    task_info = system.query_delivery_task(delivery_task.task_id)
    print(f"\n   任务ID: {task_info['task_id']}")
    print(f"   派送员: {task_info['courier']}")
    print(f"   派送区域: {task_info['delivery_area']}")
    print(f"   状态: {task_info['status']}")
    print(f"   包裹数量: {task_info['package_count']}")
    print(f"\n   包裹列表:")
    
    for i, pkg in enumerate(task_info['packages'], 1):
        print(f"   {i}. 运单号: {pkg['tracking_number']}")
        print(f"      收件人: {pkg['receiver']}")
        print(f"      地址: {pkg['address']}")
        print(f"      电话: {pkg['phone']}")
        print(f"      状态: {pkg['status']}")
        print(f"      派送次数: {pkg['attempts']}")
        print()


def main():
    """主程序"""
    print("\n" + "🚚" * 30)
    print("   快递物流管理系统 - 完整演示")
    print("🚚" * 30)
    
    # 主流程演示
    system, package = demo_main_flow()
    
    input("\n按回车键继续查看扩展流程演示...")
    
    # 扩展流程演示
    demo_exception_flow_1(system)
    
    input("\n按回车键继续...")
    
    demo_exception_flow_2(system)
    
    input("\n按回车键继续...")
    
    demo_exception_flow_3(system)
    
    input("\n按回车键继续查看系统核心能力演示...")
    
    # 系统能力演示
    demo_system_capabilities(system)
    
    print("\n" + "=" * 60)
    print("  演示完成！")
    print("=" * 60)
    print("\n系统已实现以下功能：")
    print("✓ 包裹全生命周期管理")
    print("✓ 运输路径规划")
    print("✓ 分拣与调度")
    print("✓ 运输任务管理")
    print("✓ 派送任务管理")
    print("✓ 异常处理机制")
    print("✓ 状态追踪与查询")
    print()


if __name__ == "__main__":
    main()
