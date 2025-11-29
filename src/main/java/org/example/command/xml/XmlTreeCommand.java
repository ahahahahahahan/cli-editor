package org.example.command.xml;

import org.example.command.Command;
import org.example.editor.Editor;
import org.example.editor.xml.XmlEditor;

/**
 * 显示XML树形结构的命令（不可撤销）
 */
public class XmlTreeCommand implements Command {
    @Override
    public void execute(Editor editor) {
        if (!(editor instanceof XmlEditor)) {
            throw new IllegalArgumentException("此命令仅适用于XML编辑器");
        }

        XmlEditor xmlEditor = (XmlEditor) editor;
        String tree = xmlEditor.showTree();
        System.out.println(tree);
    }

    @Override
    public String getCommandString() {
        return "xml-tree";
    }
}

