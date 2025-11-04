package org.example.command;

import org.example.editor.Editor;

/**
 * 命令接口
 */
public interface Command {
    /**
     * 执行命令
     * @param editor 编辑器对象
     */
    void execute(Editor editor);

    /**
     * 获取命令字符串表示
     */
    String getCommandString();
}
