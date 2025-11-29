package org.example.command.xml;

import org.example.command.UndoableCommand;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;
import org.example.editor.xml.XmlElement;

/**
 * 删除元素的命令
 */
public class DeleteCommand implements UndoableCommand {
    private String elementId;
    private XmlElement deletedElement;
    private XmlElement parentElement;
    private int index;

    public DeleteCommand(String elementId) {
        this.elementId = elementId;
    }

    @Override
    public void execute(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            throw new IllegalArgumentException("此命令仅适用于XML编辑器");
        }

        XmlEditor xmlEditor = (XmlEditor) editor;

        // 查找元素
        deletedElement = xmlEditor.findElementById(elementId);
        if (deletedElement == null) {
            throw new IllegalArgumentException("元素不存在: " + elementId);
        }

        // 检查是否是根元素
        if (deletedElement.isRoot()) {
            throw new IllegalArgumentException("不能删除根元素");
        }

        // 保存父元素和索引
        parentElement = deletedElement.getParent();
        index = parentElement.getChildren().indexOf(deletedElement);

        // 删除元素及其所有子元素
        parentElement.removeChild(deletedElement);
        unregisterElementAndChildren(deletedElement, xmlEditor);
        xmlEditor.markModified();
    }

    @Override
    public void undo(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            return;
        }

        XmlEditor xmlEditor = (XmlEditor) editor;
        if (deletedElement != null && parentElement != null) {
            parentElement.insertChild(index, deletedElement);
            registerElementAndChildren(deletedElement, xmlEditor);
            xmlEditor.markModified();
        }
    }

    private void unregisterElementAndChildren(XmlElement element, XmlEditor xmlEditor) {
        xmlEditor.unregisterElement(element.getId());
        for (XmlElement child : element.getChildren()) {
            unregisterElementAndChildren(child, xmlEditor);
        }
    }

    private void registerElementAndChildren(XmlElement element, XmlEditor xmlEditor) {
        xmlEditor.registerElement(element);
        for (XmlElement child : element.getChildren()) {
            registerElementAndChildren(child, xmlEditor);
        }
    }

    @Override
    public String getCommandString() {
        return String.format("delete %s", elementId);
    }
}

