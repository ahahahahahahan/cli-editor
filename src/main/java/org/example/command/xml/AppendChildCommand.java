package org.example.command.xml;

import org.example.command.UndoableCommand;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;
import org.example.editor.xml.XmlElement;

/**
 * 追加子元素的命令
 */
public class AppendChildCommand implements UndoableCommand {
    private String tagName;
    private String newId;
    private String parentId;
    private String text;
    private XmlElement insertedElement;
    private XmlElement parentElement;

    public AppendChildCommand(String tagName, String newId, String parentId, String text) {
        this.tagName = tagName;
        this.newId = newId;
        this.parentId = parentId;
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

        // 查找父元素
        parentElement = xmlEditor.findElementById(parentId);
        if (parentElement == null) {
            throw new IllegalArgumentException("父元素不存在: " + parentId);
        }

        // 创建新元素
        insertedElement = new XmlElement(tagName, newId);
        if (text != null && !text.isEmpty()) {
            insertedElement.setText(text);
        }

        // 追加子元素
        parentElement.addChild(insertedElement);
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
        return String.format("append-child %s %s %s \"%s\"", tagName, newId, parentId, text);
    }
}

