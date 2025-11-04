package org.example.observer;

/**
 * 观察者接口：
 */
public interface Observer {
    /**
     * 处理事件
     * @param event 事件对象
     */
    void onEvent(Event event);
}
