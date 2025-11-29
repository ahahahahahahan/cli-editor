package org.example.statistics;

import org.example.observer.Event;
import org.example.observer.Observer;

import java.util.HashMap;
import java.util.Map;

/**
 * 统计模块：记录每个文件的编辑时长
 * 使用观察者模式监听文件切换事件
 */
public class Statistics implements Observer {
    private Map<String, Long> editStartTimes; // 文件路径 -> 开始编辑时间（毫秒）
    private Map<String, Long> totalEditDurations; // 文件路径 -> 累计编辑时长（毫秒）
    private String currentActiveFile;

    public Statistics() {
        this.editStartTimes = new HashMap<>();
        this.totalEditDurations = new HashMap<>();
        this.currentActiveFile = null;
    }

    @Override
    public void onEvent(Event event) {
        try {
            String filePath = event.getFilePath();
            if (filePath == null) {
                return;
            }

            switch (event.getType()) {
                case FILE_LOADED:
                    // 文件加载时开始计时
                    startTiming(filePath);
                    break;
                case FILE_CLOSED:
                    // 文件关闭时停止计时
                    stopTiming(filePath);
                    break;
                case FILE_SAVED:
                    // 保存文件不影响计时
                    break;
                case FILE_MODIFIED:
                    // 文件修改不影响计时
                    break;
                case COMMAND_EXECUTED:
                    // 命令执行不影响计时
                    break;
            }
        } catch (Exception e) {
            // 统计功能失败不影响其他功能
            System.err.println("警告: 统计模块处理事件失败: " + e.getMessage());
        }
    }

    /**
     * 开始计时
     */
    private void startTiming(String filePath) {
        // 如果之前有活动文件，先停止计时
        if (currentActiveFile != null && !currentActiveFile.equals(filePath)) {
            stopTiming(currentActiveFile);
        }

        // 开始新的计时
        currentActiveFile = filePath;
        editStartTimes.put(filePath, System.currentTimeMillis());
    }

    /**
     * 停止计时
     */
    private void stopTiming(String filePath) {
        Long startTime = editStartTimes.remove(filePath);
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            totalEditDurations.put(filePath,
                    totalEditDurations.getOrDefault(filePath, 0L) + duration);
        }

        if (filePath.equals(currentActiveFile)) {
            currentActiveFile = null;
        }
    }

    /**
     * 获取文件的编辑时长（毫秒）
     */
    public long getEditDuration(String filePath) {
        long total = totalEditDurations.getOrDefault(filePath, 0L);

        // 如果文件当前正在编辑，加上当前会话的时长
        if (filePath.equals(currentActiveFile)) {
            Long startTime = editStartTimes.get(filePath);
            if (startTime != null) {
                total += System.currentTimeMillis() - startTime;
            }
        }

        return total;
    }

    /**
     * 获取格式化的编辑时长字符串
     */
    public String getFormattedDuration(String filePath) {
        long totalSeconds = getEditDuration(filePath) / 1000;

        if (totalSeconds < 60) {
            // < 1分钟：X秒
            return totalSeconds + "秒";
        } else if (totalSeconds < 3600) {
            // 1-59分钟：X分钟
            long minutes = totalSeconds / 60;
            return minutes + "分钟";
        } else if (totalSeconds < 86400) {
            // 1-23小时：X小时Y分钟
            long hours = totalSeconds / 3600;
            long minutes = (totalSeconds % 3600) / 60;
            if (minutes > 0) {
                return hours + "小时" + minutes + "分钟";
            } else {
                return hours + "小时";
            }
        } else {
            // ≥ 24小时：X天Y小时
            long days = totalSeconds / 86400;
            long hours = (totalSeconds % 86400) / 3600;
            if (hours > 0) {
                return days + "天" + hours + "小时";
            } else {
                return days + "天";
            }
        }
    }

    /**
     * 文件关闭时重置时长（根据需求，文件关闭后再次打开时长重置为0）
     */
    public void resetDuration(String filePath) {
        totalEditDurations.remove(filePath);
        editStartTimes.remove(filePath);
    }

    /**
     * 程序退出时停止所有计时
     */
    public void stopAll() {
        if (currentActiveFile != null) {
            stopTiming(currentActiveFile);
        }
    }
}

