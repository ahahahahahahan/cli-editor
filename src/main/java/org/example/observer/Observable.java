package org.example.observer;

/**
 * 可观察对象接口
 */
public interface Observable {
    /**
     * 添加观察者
     * @param observer 观察者
     */
    void addObserver(Observer observer);

    /**
     * 移除观察者
     * @param observer 观察者
     */
    void removeObserver(Observer observer);

    /**
     * 通知所有观察者
     * @param event 事件
     */
    void notifyObservers(Event event);
}
