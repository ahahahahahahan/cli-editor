package org.example.editor;

import org.example.command.Command;
import org.example.command.UndoableCommand;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 文本编辑器实现
 * 使用行数组存储文本内容
 */
public class TextEditor implements Editor {
    private List<String> lines;
    private String filePath;
    private boolean modified;
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;

    public TextEditor(String filePath) {
        this.filePath = filePath;
        this.lines = new ArrayList<>();
        this.modified = false;
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }

    @Override
    public void append(String text) {
        if (text == null) {
            text = "";
        }
        lines.add(text);
        modified = true;
    }

    @Override
    public void insert(int line, int col, String text) throws IllegalArgumentException {
        if (lines.isEmpty()) {
            if (line == 1 && col == 1) {
                // 空文件只能在1:1位置插入
                if (text.contains("\n")) {
                    // 包含换行符，需要拆分
                    String[] parts = text.split("\n", -1);
                    lines.addAll(List.of(parts));
                } else {
                    lines.add(text);
                }
                modified = true;
                return;
            } else {
                throw new IllegalArgumentException("空文件只能在1:1位置插入");
            }
        }

        validatePosition(line, col);

        String lineText = lines.get(line - 1);
        if (col > lineText.length() + 1) {
            throw new IllegalArgumentException("行号或列号越界");
        }

        if (text.contains("\n")) {
            // 包含换行符，需要拆分
            String[] parts = text.split("\n", -1);
            String prefix = lineText.substring(0, col - 1);
            String suffix = lineText.substring(col - 1);

            // 移除原行
            lines.remove(line - 1);

            // 插入新行
            if (parts.length > 0) {
                lines.add(line - 1, prefix + parts[0]);
                for (int i = 1; i < parts.length - 1; i++) {
                    lines.add(line - 1 + i, parts[i]);
                }
                if (parts.length > 1) {
                    lines.add(line - 1 + parts.length - 1, parts[parts.length - 1] + suffix);
                }
            }
        } else {
            // 不包含换行符，直接插入
            String newLine = lineText.substring(0, col - 1) + text + lineText.substring(col - 1);
            lines.set(line - 1, newLine);
        }

        modified = true;
    }

    @Override
    public void delete(int line, int col, int len) throws IllegalArgumentException {
        validatePosition(line, col);

        String lineText = lines.get(line - 1);
        if (col > lineText.length()) {
            throw new IllegalArgumentException("行号或列号越界");
        }

        if (col + len - 1 > lineText.length()) {
            throw new IllegalArgumentException("删除长度超出行尾");
        }

        String newLine = lineText.substring(0, col - 1) + lineText.substring(col - 1 + len);
        lines.set(line - 1, newLine);
        modified = true;
    }

    @Override
    public void replace(int line, int col, int len, String text) throws IllegalArgumentException {
        // 先删除，再插入
        delete(line, col, len);
        insert(line, col, text != null ? text : "");
    }

    @Override
    public String show(int startLine, int endLine) {
        if (lines.isEmpty()) {
            return "";
        }

        int actualStart = Math.max(1, startLine);
        int actualEnd = Math.min(lines.size(), endLine);

        if (actualStart > actualEnd) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = actualStart; i <= actualEnd; i++) {
            sb.append(i).append(": ").append(lines.get(i - 1));
            if (i < actualEnd) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String show() {
        if (lines.isEmpty()) {
            return "";
        }
        return show(1, lines.size());
    }

    @Override
    public String getContent() {
        return String.join("\n", lines);
    }

    @Override
    public void loadContent(String content) {
        if (content == null || content.isEmpty()) {
            lines.clear();
            return;
        }
        lines.clear();
        String[] contentLines = content.split("\n", -1);
        lines.addAll(List.of(contentLines));
        modified = false;
    }

    @Override
    public Command executeCommand(Command command) {
        if (command instanceof UndoableCommand) {
            UndoableCommand undoableCmd = (UndoableCommand) command;
            undoableCmd.execute(this);
            undoStack.push(undoableCmd);
            redoStack.clear(); // 执行新命令后清空重做栈
            return undoableCmd;
        } else {
            command.execute(this);
            return command;
        }
    }

    @Override
    public void undo() {
        if (canUndo()) {
            Command command = undoStack.pop();
            if (command instanceof UndoableCommand) {
                ((UndoableCommand) command).undo(this);
                redoStack.push(command);
            }
        }
    }

    @Override
    public void redo() {
        if (canRedo()) {
            Command command = redoStack.pop();
            if (command instanceof UndoableCommand) {
                ((UndoableCommand) command).execute(this);
                undoStack.push(command);
            }
        }
    }

    @Override
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    @Override
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    @Override
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void setModified(boolean modified) {
        this.modified = modified;
    }

    @Override
    public boolean isModified() {
        return modified;
    }

    @Override
    public int getLineCount() {
        return lines.size();
    }

    /**
     * 验证位置是否有效
     */
    private void validatePosition(int line, int col) {
        if (line < 1 || line > lines.size()) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        if (col < 1) {
            throw new IllegalArgumentException("行号或列号越界");
        }
    }

    /**
     * 获取指定行的文本
     */
    public String getLine(int line) {
        if (line < 1 || line > lines.size()) {
            return null;
        }
        return lines.get(line - 1);
    }

    /**
     * 删除指定行（用于撤销append操作）
     */
    public void removeLine(int line) {
        if (line >= 1 && line <= lines.size()) {
            lines.remove(line - 1);
            modified = true;
        }
    }
}

