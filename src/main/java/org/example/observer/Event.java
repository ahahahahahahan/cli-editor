package org.example.observer;

import org.example.command.Command;

/**
 * 事件对象
 */
public class Event {
    private EventType type;
    private Command command;
    private String filePath;
    private long timestamp;

    public Event(EventType type, Command command, String filePath) {
        this.type = type;
        this.command = command;
        this.filePath = filePath;
        this.timestamp = System.currentTimeMillis();
    }

    public EventType getType() {
        return type;
    }

    public Command getCommand() {
        return command;
    }

    public String getFilePath() {
        return filePath;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
