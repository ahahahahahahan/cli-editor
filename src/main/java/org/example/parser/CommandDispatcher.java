package org.example.parser;

import org.example.editor.EditorType;
import org.example.workspace.Workspace;

/**
 * 命令分发器接口：用于根据编辑器类型分发命令到不同的处理器
 */
public interface CommandDispatcher {
    /**
     * 检查命令是否适用于当前编辑器类型
     * @param command 命令名称
     * @param editorType 编辑器类型
     * @return 如果命令适用于该编辑器类型，返回true
     */
    boolean canHandle(String command, EditorType editorType);

    /**
     * 处理命令
     * @param command 命令名称
     * @param args 命令参数
     * @param workspace 工作区
     * @param scanner 输入扫描器（用于需要用户输入的命令）
     * @param logging 日志模块
     * @return 是否成功处理
     * @throws Exception 处理过程中的异常
     */
    boolean handleCommand(String command, String args, Workspace workspace,
                          java.util.Scanner scanner, org.example.logging.Logging logging)
            throws Exception;
}

