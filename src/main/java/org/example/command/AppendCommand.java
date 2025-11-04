package org.example.command;

import org.example.editor.Editor;

/**
 * 追加文本命令（通用实现）
 */
public class AppendCommand implements UndoableCommand {
    private String text;
    // 记录从文末哪一行哪一列开始追加，以及追加长度，供撤销使用
    private int startLine;
    private int startCol;
    private int appendedLen;

    public AppendCommand(String text) {
        this.text = text;
    }

    @Override
    public void execute(Editor editor) {
        String content = editor.show();
        int lineCount = editor.getLineCount();
        if (lineCount <= 0) {
            startLine = 1;
            startCol = 1;
        } else {
            startLine = lineCount;
            int lastNewline = content.lastIndexOf('\n');
            int lastLineLen = (lastNewline == -1) ? content.length() : (content.length() - lastNewline - 1);
            startCol = lastLineLen + 1; // 列从1开始
        }
        appendedLen = text != null ? text.length() : 0;
        editor.append(text);
    }

    @Override
    public void undo(Editor editor) {
        if (appendedLen > 0) {
            editor.delete(startLine, startCol, appendedLen);
        }
    }

    @Override
    public String getCommandString() {
        return "append \"" + text + "\"";
    }
}

