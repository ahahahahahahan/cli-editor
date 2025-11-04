package org.example.command;

import org.example.editor.Editor;

/**
 * 插入文本命令
 */
public class InsertCommand implements UndoableCommand {
    private int line;
    private int col;
    private String text;

    public InsertCommand(int line, int col, String text) {
        this.line = line;
        this.col = col;
        this.text = text;
    }

    @Override
    public void execute(Editor editor) {
        editor.insert(line, col, text);
    }

    @Override
    public void undo(Editor editor) {
        if (text != null && !text.isEmpty()) {
            editor.delete(line, col, text.length());
        }
    }

    @Override
    public String getCommandString() {
        return "insert " + line + ":" + col + " \"" + text + "\"";
    }
}

