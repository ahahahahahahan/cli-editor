package org.example.editor;

import org.example.command.Command;

/**
 * 编辑器接口
 * 定义编辑器的基本操作
 */
public interface Editor {
    /**
     * 追加文本到文件末尾
     */
    void append(String text);

    /**
     * 在指定位置插入文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param text 要插入的文本
     * @throws IllegalArgumentException 如果位置越界
     */
    void insert(int line, int col, String text) throws IllegalArgumentException;

    /**
     * 删除指定位置的字符
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param len 删除长度
     * @throws IllegalArgumentException 如果位置或长度越界
     */
    void delete(int line, int col, int len) throws IllegalArgumentException;

    /**
     * 替换指定位置的文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param len 替换长度
     * @param text 替换文本
     * @throws IllegalArgumentException 如果位置或长度越界
     */
    void replace(int line, int col, int len, String text) throws IllegalArgumentException;

    /**
     * 显示指定范围的内容
     * @param startLine 起始行（包含，从1开始）
     * @param endLine 结束行（包含）
     * @return 显示的内容字符串
     */
    String show(int startLine, int endLine);

    /**
     * 显示全文
     * @return 全文内容
     */
    String show();

    /**
     * 获取文本内容（用于保存）
     * @return 完整文本内容
     */
    String getContent();

    /**
     * 加载文件内容
     * @param content 文件内容
     */
    void loadContent(String content);

    /**
     * 执行命令并返回可撤销的命令对象
     * @param command 命令对象
     * @return 可撤销的命令对象（用于undo/redo）
     */
    Command executeCommand(Command command);

    /**
     * 撤销上一次操作
     */
    void undo();

    /**
     * 重做上一次撤销的操作
     */
    void redo();

    /**
     * 检查是否有可撤销的操作
     */
    boolean canUndo();

    /**
     * 检查是否有可重做的操作
     */
    boolean canRedo();

    /**
     * 获取文件路径
     */
    String getFilePath();

    /**
     * 设置文件路径
     */
    void setFilePath(String filePath);

    /**
     * 标记为已修改
     */
    void setModified(boolean modified);

    /**
     * 检查是否已修改
     */
    boolean isModified();

    /**
     * 获取总行数
     */
    int getLineCount();
}

