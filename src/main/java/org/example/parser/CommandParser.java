package org.example.parser;

import org.example.editor.EditorType;
import org.example.logging.Logging;
import org.example.workspace.Workspace;

import java.io.File;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 命令解析器：解析用户输入的命令字符串并执行相应操作
 */
public class CommandParser {
    private Workspace workspace;
    private Scanner scanner;
    private Logging logging;
    private org.example.statistics.Statistics statistics;
    private List<CommandDispatcher> dispatchers;

    public CommandParser(Workspace workspace, Scanner scanner, Logging logging) {
        this.workspace = workspace;
        this.scanner = scanner;
        this.logging = logging;
        this.statistics = null; // 将在Main中设置
        this.dispatchers = new ArrayList<>();

        // 注册文本编辑器命令分发器
        dispatchers.add(new TextCommandDispatcher());

        // Lab2扩展：注册XML编辑器命令分发器
        dispatchers.add(new XmlCommandDispatcher());
    }

    /**
     * 设置统计模块（用于显示编辑时长）
     */
    public void setStatistics(org.example.statistics.Statistics statistics) {
        this.statistics = statistics;
    }

    /**
     * 解析并执行命令
     */
    public boolean parseAndExecute(String input) {
        if (input == null || input.trim().isEmpty()) {
            return true;
        }

        String[] parts = input.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";

        try {
            switch (command) {
                case "load":
                    handleLoad(args);
                    break;
                case "save":
                    handleSave(args);
                    break;
                case "init":
                    handleInit(args);
                    break;
                case "close":
                    handleClose(args);
                    break;
                case "edit":
                    handleEdit(args);
                    break;
                case "editor-list":
                    handleEditorList();
                    break;
                case "xml-tree":
                    handleXmlTree(args);
                    break;
                case "spell-check":
                    handleSpellCheck(args);
                    break;
                case "dir-tree":
                    handleDirTree(args);
                    break;
                case "undo":
                    handleUndo();
                    break;
                case "redo":
                    handleRedo();
                    break;
                case "exit":
                    return false;
                case "append":
                case "insert":
                case "delete":
                case "replace":
                case "show":
                    // 使用命令分发器处理编辑器特定命令
                    handleEditorCommand(command, args);
                    break;
                case "log-on":
                    handleLogOn(args);
                    break;
                case "log-off":
                    handleLogOff(args);
                    break;
                case "log-show":
                    handleLogShow(args);
                    break;
                default:
                    System.out.println("未知命令: " + command);
                    break;
            }
        } catch (Exception e) {
            System.out.println("错误: " + e.getMessage());
        }

        return true;
    }

    private void handleLoad(String args) throws Exception {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("load命令需要文件路径参数");
        }
        workspace.loadFile(args.trim());
        System.out.println("文件已加载: " + args.trim());
    }

    private void handleSave(String args) throws Exception {
        if (args.isEmpty()) {
            // 保存当前活动文件
            workspace.saveFile(workspace.getActiveFilePath());
            System.out.println("文件已保存: " + workspace.getActiveFilePath());
        } else if (args.trim().equals("all")) {
            workspace.saveAll();
            System.out.println("所有文件已保存");
        } else {
            workspace.saveFile(args.trim());
            System.out.println("文件已保存: " + args.trim());
        }
    }

    private void handleInit(String args) throws Exception {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("init命令需要文件类型参数: init <text|xml> [with-log]");
        }

        String[] parts = args.trim().split("\\s+");
        String type = parts[0].toLowerCase();
        boolean withLog = args.contains("with-log");

        if (!type.equals("text") && !type.equals("xml")) {
            throw new IllegalArgumentException("init命令类型必须是text或xml: init <text|xml> [with-log]");
        }

        // 根据类型生成临时文件路径（实际使用时应该由用户指定）
        // 这里为了简化，使用临时文件名
        String extension = type.equals("xml") ? ".xml" : ".txt";
        String filePath = "untitled" + System.currentTimeMillis() + extension;

        workspace.createBuffer(filePath, withLog);
        System.out.println("新缓冲区已创建: " + filePath);
    }

    private void handleClose(String args) throws Exception {
        String filePath;
        if (args.isEmpty()) {
            filePath = workspace.getActiveFilePath();
        } else {
            filePath = args.trim();
        }

        if (filePath == null) {
            throw new IllegalStateException("没有活动文件");
        }

        if (workspace.isModified(filePath)) {
            System.out.print("文件已修改，是否保存? (y/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("y")) {
                workspace.saveFile(filePath);
            }
        }

        workspace.closeFile(filePath);
        System.out.println("文件已关闭: " + filePath);
    }

    private void handleEdit(String args) throws Exception {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("edit命令需要文件路径参数");
        }
        workspace.switchActiveFile(args.trim());
        System.out.println("已切换到文件: " + args.trim());
    }

    private void handleEditorList() {
        List<String> files = workspace.getOpenFiles();
        String activeFile = workspace.getActiveFilePath();

        if (files.isEmpty()) {
            System.out.println("没有打开的文件");
            return;
        }

        for (String filePath : files) {
            String fileName = new File(filePath).getName();
            String prefix = filePath.equals(activeFile) ? "* " : "  ";
            String suffix = workspace.isModified(filePath) ? " [modified]" : "";
            
            // 显示编辑时长
            String duration = "";
            if (statistics != null) {
                duration = " (" + statistics.getFormattedDuration(filePath) + ")";
            }
            
            System.out.println(prefix + fileName + suffix + duration);
        }
    }

    private void handleDirTree(String args) {
        String path = args.isEmpty() ? "." : args.trim();
        File dir = new File(path);
        printDirTree(dir, "", true);
    }

    private void printDirTree(File dir, String prefix, boolean isLast) {
        if (!dir.exists()) {
            System.out.println("目录不存在: " + dir.getPath());
            return;
        }

        System.out.println(prefix + (isLast ? "└── " : "├── ") + dir.getName());

        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                Arrays.sort(files, (f1, f2) -> {
                    if (f1.isDirectory() && !f2.isDirectory()) {
                        return -1;
                    }
                    if (!f1.isDirectory() && f2.isDirectory()) {
                        return 1;
                    }
                    return f1.getName().compareTo(f2.getName());
                });

                for (int i = 0; i < files.length; i++) {
                    boolean last = (i == files.length - 1);
                    String newPrefix = prefix + (isLast ? "    " : "│   ");
                    printDirTree(files[i], newPrefix, last);
                }
            }
        }
    }

    private void handleUndo() {
        workspace.undo();
        System.out.println("已撤销");
    }

    private void handleRedo() {
        workspace.redo();
        System.out.println("已重做");
    }

    /**
     * 使用命令分发器处理编辑器特定命令
     */
    private void handleEditorCommand(String command, String args) throws Exception {
        EditorType editorType = workspace.getActiveEditorType();
        if (editorType == null) {
            throw new IllegalStateException("没有活动文件");
        }

        // 查找能够处理该命令的分发器
        for (CommandDispatcher dispatcher : dispatchers) {
            if (dispatcher.canHandle(command, editorType)) {
                dispatcher.handleCommand(command, args, workspace, scanner, logging);
                return;
            }
        }

        // 如果没有找到合适的分发器，根据编辑器类型提示错误
        if (editorType == EditorType.XML) {
            throw new IllegalArgumentException(
                    "XML文件需使用结构化编辑命令（如xml-add、xml-delete等）。" +
                            "文本编辑命令（" + command + "）仅适用于.txt文件。");
        } else {
            // 文本编辑器命令，但找不到分发器（理论上不应该发生）
            throw new UnsupportedOperationException(
                    "命令 " + command + " 当前不支持该编辑器类型：" + editorType);
        }
    }

    private void handleLogOn(String args) {
        String filePath = args.isEmpty() ? workspace.getActiveFilePath() : args.trim();
        if (filePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        logging.enableLogging(filePath);
        System.out.println("已为文件启用日志: " + filePath);
    }

    private void handleLogOff(String args) {
        String filePath = args.isEmpty() ? workspace.getActiveFilePath() : args.trim();
        if (filePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        logging.disableLogging(filePath);
        System.out.println("已为文件关闭日志: " + filePath);
    }

    private void handleLogShow(String args) {
        String filePath = args.isEmpty() ? workspace.getActiveFilePath() : args.trim();
        if (filePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        String logContent = logging.showLog(filePath);
        System.out.println(logContent);
    }

    private void handleXmlTree(String args) throws Exception {
        // xml-tree [file]
        String filePath = args.trim();
        if (filePath.isEmpty()) {
            // 显示当前活动文件
            EditorType editorType = workspace.getActiveEditorType();
            if (editorType != EditorType.XML) {
                throw new IllegalArgumentException("xml-tree命令仅适用于XML文件");
            }
            workspace.executeCommand(new org.example.command.xml.XmlTreeCommand());
        } else {
            // 显示指定文件
            org.example.editor.Editor editor = workspace.getEditor(filePath);
            if (editor == null) {
                throw new IllegalArgumentException("文件未打开: " + filePath);
            }
            if (!(editor instanceof org.example.editor.xml.XmlEditor)) {
                throw new IllegalArgumentException("文件不是XML文件: " + filePath);
            }
            org.example.editor.xml.XmlEditor xmlEditor = (org.example.editor.xml.XmlEditor) editor;
            System.out.println(xmlEditor.showTree());
        }
    }

    private void handleSpellCheck(String args) throws Exception {
        // spell-check [file]
        String filePath = args.trim();
        if (filePath.isEmpty()) {
            filePath = workspace.getActiveFilePath();
            if (filePath == null) {
                throw new IllegalStateException("没有活动文件");
            }
        }

        org.example.editor.Editor editor = workspace.getEditor(filePath);
        if (editor == null) {
            throw new IllegalArgumentException("文件未打开: " + filePath);
        }

        // 获取拼写检查器（使用简单实现作为默认）
        org.example.spellcheck.SpellChecker spellChecker = new org.example.spellcheck.SimpleSpellChecker();
        
        // 获取文件内容
        String content = editor.getContent();
        
        // 执行拼写检查
        java.util.List<org.example.spellcheck.SpellError> errors = spellChecker.check(content);

        // 显示结果
        if (errors.isEmpty()) {
            System.out.println("拼写检查结果:\n未发现拼写错误");
        } else {
            System.out.println("拼写检查结果:");
            for (org.example.spellcheck.SpellError error : errors) {
                String suggestion = error.getSuggestion();
                if (suggestion.isEmpty()) {
                    System.out.println(String.format("第%d行，第%d列: \"%s\"", 
                        error.getLine(), error.getColumn(), error.getWord()));
                } else {
                    System.out.println(String.format("第%d行，第%d列: \"%s\" -> 建议: %s", 
                        error.getLine(), error.getColumn(), error.getWord(), suggestion));
                }
            }
        }
    }

}

