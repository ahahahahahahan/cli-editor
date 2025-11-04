package org.example.command;

import org.example.editor.Editor;

/**
 * 删除文本命令
 */
public class DeleteCommand implements UndoableCommand {
    private int line;
    private int col;
    private int len;
    private String deletedText; // 用于撤销时恢复

    public DeleteCommand(int line, int col, int len) {
        this.line = line;
        this.col = col;
        this.len = len;
    }

    @Override
    public void execute(Editor editor) {
        // 通过 show(line,line) 获取该行内容，截取即将删除的文本作为备份
        String lineText = editor.show(line, line);
        if (lineText != null) {
            int lineLen = lineText.length();
            if (col <= lineLen) {
                int actualLen = Math.min(len, lineLen - col + 1);
                deletedText = lineText.substring(Math.max(0, col - 1), Math.max(0, col - 1 + actualLen));
            } else {
                deletedText = "";
            }
        }
        editor.delete(line, col, len);
    }

    @Override
    public void undo(Editor editor) {
        if (deletedText != null) {
            editor.insert(line, col, deletedText);
        }
    }

    @Override
    public String getCommandString() {
        return "delete " + line + ":" + col + " " + len;
    }
}

