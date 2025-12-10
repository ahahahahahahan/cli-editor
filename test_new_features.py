#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
派送异常处理与收件人签收功能测试脚本
"""

from domain_model import (
    LogisticsSystem, Station, StationType,
    Address, Contact, DeliveryExceptionType
)


def test_signature():
    """测试签收功能"""
    print("\n" + "="*60)
    print("测试1：收件人签收功能")
    print("="*60)
    
    system = LogisticsSystem()
    
    outlet = Station("SH001", "上海网点",
                     Address("上海市", "上海", "徐汇区", "漕河泾"),
                     StationType.OUTLET)
    destination = Station("BJ001", "北京网点",
                         Address("北京市", "北京", "朝阳区", "望京"),
                         StationType.OUTLET)
    
    system.register_station(outlet)
    system.register_station(destination)
    
    sender = Contact("李四", "13900139000",
                    Address("上海市", "上海", "徐汇区", "漕河泾"))
    receiver = Contact("张三", "13800138000",
                      Address("北京市", "北京", "朝阳区", "望京"))
    
    package = system.create_package(
        sender, receiver, 2.5, (20, 15, 10),
        outlet, destination
    )
    
    delivery_task = system.create_delivery_task(
        "王五", "朝阳区望京片区", [package]
    )
    
    print(f"\n创建包裹: {package.tracking_number}")
    print(f"创建派送任务: {delivery_task.task_id}")
    
    result = delivery_task.deliver_package(
        package.tracking_number,
        success=True,
        note="包裹状态良好",
        recipient_name="张三",
        recipient_phone="13800138000"
    )
    
    if result:
        print("\n签收成功！")
        signed_info = delivery_task.signed_packages.get(package.tracking_number)
        print(f"  签收人: {signed_info['recipient_name']}")
        print(f"  签收人电话: {signed_info['recipient_phone']}")
        print(f"  签收时间: {signed_info['signed_at']}")
        print(f"  签收备注: {signed_info['note']}")
        print(f"\n包裹状态: {package.current_status.value}")


def test_exception():
    """测试异常处理功能"""
    print("\n" + "="*60)
    print("测试2：派送异常处理功能")
    print("="*60)
    
    system = LogisticsSystem()
    
    outlet = Station("SH001", "上海网点",
                     Address("上海市", "上海", "徐汇区", "漕河泾"),
                     StationType.OUTLET)
    destination = Station("BJ001", "北京网点",
                         Address("北京市", "北京", "朝阳区", "望京"),
                         StationType.OUTLET)
    
    system.register_station(outlet)
    system.register_station(destination)
    
    sender = Contact("李四", "13900139000",
                    Address("上海市", "上海", "徐汇区", "漕河泾"))
    receiver = Contact("王六", "13700137000",
                      Address("北京市", "北京", "朝阳区", "望京"))
    
    package = system.create_package(
        sender, receiver, 3.0, (25, 20, 15),
        outlet, destination
    )
    
    delivery_task = system.create_delivery_task(
        "赵七", "朝阳区望京片区", [package]
    )
    
    print(f"\n创建包裹: {package.tracking_number}")
    print(f"创建派送任务: {delivery_task.task_id}")
    
    result = delivery_task.record_delivery_exception(
        package.tracking_number,
        DeliveryExceptionType.RECIPIENT_NOT_HOME,
        "收件人不在家，邻居说下午3点回来",
        "二次派送"
    )
    
    if result:
        print("\n异常已记录！")
        exceptions = delivery_task.delivery_exceptions.get(package.tracking_number, [])
        for exc in exceptions:
            print(f"  异常类型: {exc.exception_type.value}")
            print(f"  异常描述: {exc.description}")
            print(f"  处理方式: {exc.handling_method}")
        print(f"\n包裹状态: {package.current_status.value}")
        print(f"派送尝试次数: {delivery_task.delivery_attempts.get(package.tracking_number, 0)}")


if __name__ == "__main__":
    print("\n" + "="*60)
    print("派送异常处理与收件人签收功能测试")
    print("="*60)
    
    test_signature()
    test_exception()
    
    print("\n" + "="*60)
    print("所有测试完成！")
    print("="*60 + "\n")

