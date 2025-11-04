package org.example.command;

import org.example.editor.Editor;

/**
 * 可撤销的命令接口：继承Command，增加undo方法
 */
public interface UndoableCommand extends Command {
    /**
     * 撤销命令
     * @param editor 编辑器对象
     */
    void undo(Editor editor);
}

