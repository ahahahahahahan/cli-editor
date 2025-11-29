package org.example.command.xml;

import org.example.command.UndoableCommand;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;
import org.example.editor.xml.XmlElement;

/**
 * 在目标元素前插入元素的命令
 */
public class InsertBeforeCommand implements UndoableCommand {
    private String tagName;
    private String newId;
    private String targetId;
    private String text;
    private XmlElement insertedElement;
    private XmlElement targetElement;
    private XmlElement parentElement;

    public InsertBeforeCommand(String tagName, String newId, String targetId, String text) {
        this.tagName = tagName;
        this.newId = newId;
        this.targetId = targetId;
        this.text = text != null ? text : "";
    }

    @Override
    public void execute(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            throw new IllegalArgumentException("此命令仅适用于XML编辑器");
        }

        XmlEditor xmlEditor = (XmlEditor) editor;

        // 检查newId是否已存在
        if (xmlEditor.getAllIds().contains(newId)) {
            throw new IllegalArgumentException("元素ID已存在: " + newId);
        }

        // 查找目标元素
        targetElement = xmlEditor.findElementById(targetId);
        if (targetElement == null) {
            throw new IllegalArgumentException("目标元素不存在: " + targetId);
        }

        // 检查是否是根元素
        if (targetElement.isRoot()) {
            throw new IllegalArgumentException("不能在根元素前插入元素");
        }

        // 创建新元素
        insertedElement = new XmlElement(tagName, newId);
        if (text != null && !text.isEmpty()) {
            insertedElement.setText(text);
        }

        // 找到父元素和插入位置
        parentElement = targetElement.getParent();
        int index = parentElement.getChildren().indexOf(targetElement);

        // 插入元素
        parentElement.insertChild(index, insertedElement);
        xmlEditor.registerElement(insertedElement);
        xmlEditor.markModified();
    }

    @Override
    public void undo(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            return;
        }

        XmlEditor xmlEditor = (XmlEditor) editor;
        if (insertedElement != null && parentElement != null) {
            parentElement.removeChild(insertedElement);
            xmlEditor.unregisterElement(newId);
            xmlEditor.markModified();
        }
    }

    @Override
    public String getCommandString() {
        return String.format("insert-before %s %s %s \"%s\"", tagName, newId, targetId, text);
    }
}

