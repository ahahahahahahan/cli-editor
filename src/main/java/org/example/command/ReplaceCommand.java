package org.example.command;

import org.example.editor.Editor;

/**
 * 替换文本命令
 */
public class ReplaceCommand implements UndoableCommand {
    private int line;
    private int col;
    private int len;
    private String newText;
    private String oldText; // 用于撤销

    public ReplaceCommand(int line, int col, int len, String newText) {
        this.line = line;
        this.col = col;
        this.len = len;
        this.newText = newText != null ? newText : "";
    }

    @Override
    public void execute(Editor editor) {
        // 保存被替换的文本：读取目标行，再按列与长度截取
        String lineText = editor.show(line, line);
        if (lineText != null) {
            int lineLen = lineText.length();
            if (col <= lineLen) {
                int actualLen = Math.min(len, lineLen - col + 1);
                oldText = lineText.substring(Math.max(0, col - 1), Math.max(0, col - 1 + actualLen));
            } else {
                oldText = "";
            }
        }
        editor.replace(line, col, len, newText);
    }

    @Override
    public void undo(Editor editor) {
        // 先删除新文本，再恢复旧文本
        editor.delete(line, col, newText.length());
        if (oldText != null && !oldText.isEmpty()) {
            editor.insert(line, col, oldText);
        }
    }

    @Override
    public String getCommandString() {
        return "replace " + line + ":" + col + " " + len + " \"" + newText + "\"";
    }
}
