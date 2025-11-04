package org.example.command;

import org.example.editor.Editor;

/**
 * 显示文本命令
 */
public class ShowCommand implements Command {
    private Integer startLine;
    private Integer endLine;

    public ShowCommand() {
        this.startLine = null;
        this.endLine = null;
    }

    public ShowCommand(int startLine, int endLine) {
        this.startLine = startLine;
        this.endLine = endLine;
    }

    @Override
    public void execute(Editor editor) {
        String content;
        if (startLine != null && endLine != null) {
            content = editor.show(startLine, endLine);
        } else {
            content = editor.show();
        }
        System.out.println(content);
    }

    @Override
    public String getCommandString() {
        if (startLine != null && endLine != null) {
            return "show " + startLine + ":" + endLine;
        } else {
            return "show";
        }
    }
}

