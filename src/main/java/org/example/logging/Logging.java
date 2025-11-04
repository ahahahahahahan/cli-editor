package org.example.logging;

import org.example.observer.Event;
import org.example.observer.EventType;
import org.example.observer.Observer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志模块：使用观察者模式监听命令、执行事件
 */
public class Logging implements Observer {
    private Map<String, Boolean> loggingStatus; // 文件路径 -> 是否启用日志
    private Map<String, PrintWriter> logWriters; // 文件路径 -> 日志写入器
    private SimpleDateFormat dateFormat;
    private String sessionStartTime;
    private boolean sessionStarted;

    public Logging() {
        this.loggingStatus = new HashMap<>();
        this.logWriters = new HashMap<>();
        this.dateFormat = new SimpleDateFormat("yyyyMMdd HH:mm:ss");
        this.sessionStartTime = dateFormat.format(new Date());
        this.sessionStarted = false;
    }

    /**
     * 为指定文件启用日志
     */
    public void enableLogging(String filePath) {
        try {
            String logFilePath = getLogFilePath(filePath);
            File logFile = new File(logFilePath);

            // 如果文件不存在，创建新文件并写入会话开始标记
            boolean isNewFile = !logFile.exists();

            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(logFile, true),
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            if (isNewFile || !sessionStarted) {
                writer.println("session start at " + sessionStartTime);
                sessionStarted = true;
            }

            logWriters.put(filePath, writer);
            loggingStatus.put(filePath, true);
        } catch (IOException e) {
            System.err.println("警告: 无法创建日志文件: " + e.getMessage());
        }
    }

    /**
     * 为指定文件禁用日志
     */
    public void disableLogging(String filePath) {
        PrintWriter writer = logWriters.remove(filePath);
        if (writer != null) {
            writer.close();
        }
        loggingStatus.put(filePath, false);
    }

    /**
     * 检查指定文件是否启用日志
     */
    public boolean isLoggingEnabled(String filePath) {
        return loggingStatus.getOrDefault(filePath, false);
    }

    /**
     * 处理事件
     */
    @Override
    public void onEvent(Event event) {
        String filePath = event.getFilePath();
        if (filePath == null) {
            return;
        }

        // 处理文件加载事件：检查文件第一行是否是 "# log"
        if (event.getType() == EventType.FILE_LOADED) {
            try {
                // 读取文件第一行检查
                File file = new File(filePath);
                if (file.exists()) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    new FileInputStream(file),
                                    StandardCharsets.UTF_8
                            )
                    )) {
                        String firstLine = reader.readLine();
                        if (firstLine != null && firstLine.trim().equals("# log")) {
                            // 自动启用日志
                            enableLogging(filePath);
                        }
                    }
                }
            } catch (IOException e) {
                // 读取失败不影响程序运行
            }
            return;
        }

        // 只记录已启用日志的文件
        if (!isLoggingEnabled(filePath)) {
            return;
        }

        // 记录命令执行事件
        if (event.getType() == EventType.COMMAND_EXECUTED && event.getCommand() != null) {
            PrintWriter writer = logWriters.get(filePath);
            if (writer == null) {
                return;
            }

            try {
                String timestamp = dateFormat.format(new Date(event.getTimestamp()));
                String commandStr = event.getCommand().getCommandString();
                writer.println(timestamp + " " + commandStr);
            } catch (Exception e) {
                System.err.println("警告: 日志记录失败: " + e.getMessage());
            }
        }
    }

    /**
     * 显示日志内容
     */
    public String showLog(String filePath) {
        String logFilePath = getLogFilePath(filePath);
        File logFile = new File(logFilePath);

        if (!logFile.exists()) {
            return "日志文件不存在";
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(logFile),
                        StandardCharsets.UTF_8
                )
        )) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString().trim();
        } catch (IOException e) {
            return "读取日志文件失败: " + e.getMessage();
        }
    }

    /**
     * 获取日志文件路径
     */
    private String getLogFilePath(String filePath) {
        File file = new File(filePath);
        String fileName = file.getName();
        return file.getParent() != null
                ? new File(file.getParent(), "." + fileName + ".log").getPath()
                : "." + fileName + ".log";
    }

    /**
     * 关闭所有日志文件
     */
    public void closeAll() {
        for (PrintWriter writer : logWriters.values()) {
            writer.close();
        }
        logWriters.clear();
    }
}
