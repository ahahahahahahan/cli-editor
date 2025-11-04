package org.example.observer;

/**
 * 事件类型枚举
 */
public enum EventType {
    COMMAND_EXECUTED,  // 命令执行事件
    FILE_LOADED,       // 文件加载事件
    FILE_SAVED,        // 文件保存事件
    FILE_CLOSED,       // 文件关闭事件
    FILE_MODIFIED      // 文件修改事件
}
