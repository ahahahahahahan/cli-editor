package org.example.command.xml;

import org.example.command.UndoableCommand;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;
import org.example.editor.xml.XmlElement;

/**
 * 修改元素ID的命令
 */
public class EditIdCommand implements UndoableCommand {
    private String oldId;
    private String newId;
    private XmlElement element;

    public EditIdCommand(String oldId, String newId) {
        this.oldId = oldId;
        this.newId = newId;
    }

    @Override
    public void execute(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            throw new IllegalArgumentException("此命令仅适用于XML编辑器");
        }

        XmlEditor xmlEditor = (XmlEditor) editor;

        // 查找元素
        element = xmlEditor.findElementById(oldId);
        if (element == null) {
            throw new IllegalArgumentException("元素不存在: " + oldId);
        }

        // 检查是否是根元素
        if (element.isRoot()) {
            throw new IllegalArgumentException("不建议修改根元素ID");
        }

        // 检查newId是否已被占用
        if (xmlEditor.getAllIds().contains(newId)) {
            throw new IllegalArgumentException("目标ID已存在: " + newId);
        }

        // 更新ID
        xmlEditor.unregisterElement(oldId);
        element.setId(newId);
        xmlEditor.registerElement(element);
        xmlEditor.markModified();
    }

    @Override
    public void undo(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            return;
        }

        XmlEditor xmlEditor = (XmlEditor) editor;
        if (element != null) {
            xmlEditor.unregisterElement(newId);
            element.setId(oldId);
            xmlEditor.registerElement(element);
            xmlEditor.markModified();
        }
    }

    @Override
    public String getCommandString() {
        return String.format("edit-id %s %s", oldId, newId);
    }
}

