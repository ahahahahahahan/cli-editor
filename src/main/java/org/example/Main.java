package org.example;

import org.example.logging.Logging;
import org.example.parser.CommandParser;
import org.example.workspace.Workspace;
import org.example.editor.EditorFactory;
import org.example.editor.EditorType;
import org.example.statistics.Statistics;

import java.util.Scanner;

/**
 * 编辑器主程序
 */
public class Main {
    private static Workspace workspace;
    private static Logging logging;
    private static Statistics statistics;
    private static CommandParser parser;
    private static Scanner scanner;

    public static void main(String[] args) {
        System.out.println("=== 编辑器 ===");
        System.out.println("输入命令开始使用，输入 exit 退出");
        System.out.println();

        // 初始化组件
        workspace = new Workspace();
        logging = new Logging();
        statistics = new Statistics();
        scanner = new Scanner(System.in);
        parser = new CommandParser(workspace, scanner, logging);
        parser.setStatistics(statistics); // 设置统计模块
        // 启动时选择默认编辑器类型
        selectDefaultEditorType(scanner);

        // 注册观察者
        workspace.addObserver(logging);
        workspace.addObserver(statistics);

        // 恢复工作区状态
        workspace.restoreState();

        // 主循环
        boolean running = true;
        while (running) {
            try {
                System.out.print("> ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                running = parser.parseAndExecute(input);

                if (!running) {
                    // 退出前处理
                    handleExit();
                }

            } catch (Exception e) {
                System.out.println("错误: " + e.getMessage());
                e.printStackTrace();
            }
        }

        scanner.close();
    }

    /**
     * 处理退出操作
     */
    private static void handleExit() {
        System.out.println("正在退出...");

        // 检查是否有未保存的文件
        for (String filePath : workspace.getOpenFiles()) {
            if (workspace.isModified(filePath)) {
                System.out.print("文件已修改，是否保存? (y/n): " + filePath + " ");
                String answer = scanner.nextLine().trim().toLowerCase();
                if (answer.equals("y")) {
                    try {
                        workspace.saveFile(filePath);
                        System.out.println("文件已保存: " + filePath);
                    } catch (Exception e) {
                        System.out.println("保存失败: " + e.getMessage());
                    }
                }
            }
        }

        // 保存工作区状态
        workspace.saveState();

        // 停止统计
        statistics.stopAll();

        // 关闭日志
        logging.closeAll();

        System.out.println("再见！");
    }

    /**
     * 交互式选择编辑器类型，并设置到 EditorFactory。
     */
    private static void selectDefaultEditorType(Scanner scanner) {
        System.out.print("请选择默认编辑器类型 (输入txt/xml，回车则默认txt编辑器): ");
        String choice = scanner.nextLine().trim().toLowerCase();
        EditorType selected;
        if ("xml".equals(choice)) {
            selected = EditorType.XML;
            System.out.println("已选择 XML 编辑器。");
        } else {
            selected = EditorType.TEXT;
            System.out.println("已选择 TXT 文本编辑器。");
        }
        EditorFactory.setPreferredType(selected);
    }
}
