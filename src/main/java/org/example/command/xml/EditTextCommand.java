package org.example.command.xml;

import org.example.command.UndoableCommand;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;
import org.example.editor.xml.XmlElement;

/**
 * 修改元素文本的命令
 */
public class EditTextCommand implements UndoableCommand {
    private String elementId;
    private String newText;
    private String oldText;
    private XmlElement element;

    public EditTextCommand(String elementId, String newText) {
        this.elementId = elementId;
        this.newText = newText != null ? newText : "";
    }

    @Override
    public void execute(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            throw new IllegalArgumentException("此命令仅适用于XML编辑器");
        }

        XmlEditor xmlEditor = (XmlEditor) editor;

        // 查找元素
        element = xmlEditor.findElementById(elementId);
        if (element == null) {
            throw new IllegalArgumentException("元素不存在: " + elementId);
        }

        // 保存旧文本
        oldText = element.getText();

        // 更新文本
        element.setText(newText);
        xmlEditor.markModified();
    }

    @Override
    public void undo(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            return;
        }

        XmlEditor xmlEditor = (XmlEditor) editor;
        if (element != null) {
            element.setText(oldText);
            xmlEditor.markModified();
        }
    }

    @Override
    public String getCommandString() {
        return String.format("edit-text %s \"%s\"", elementId, newText);
    }
}

