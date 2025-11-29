package org.example.parser;

import org.example.command.xml.*;
import org.example.editor.EditorType;
import org.example.logging.Logging;
import org.example.workspace.Workspace;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * XML编辑器命令分发器
 * 处理适用于XML编辑器的命令
 */
public class XmlCommandDispatcher implements CommandDispatcher {

    @Override
    public boolean canHandle(String command, EditorType editorType) {
        // XML命令仅适用于XML编辑器
        if (editorType != EditorType.XML) {
            return false;
        }

        // XML编辑命令列表
        return command.equals("insert-before") ||
                command.equals("append-child") ||
                command.equals("edit-id") ||
                command.equals("edit-text") ||
                command.equals("delete") ||
                command.equals("xml-tree");
    }

    @Override
    public boolean handleCommand(String command, String args, Workspace workspace,
                                 Scanner scanner, Logging logging) throws Exception {
        switch (command) {
            case "insert-before":
                handleInsertBefore(args, workspace);
                break;
            case "append-child":
                handleAppendChild(args, workspace);
                break;
            case "edit-id":
                handleEditId(args, workspace);
                break;
            case "edit-text":
                handleEditText(args, workspace);
                break;
            case "delete":
                handleDelete(args, workspace);
                break;
            case "xml-tree":
                handleXmlTree(args, workspace);
                break;
            default:
                return false;
        }
        return true;
    }

    private void handleInsertBefore(String args, Workspace workspace) throws Exception {
        // insert-before <tag> <newId> <targetId> ["text"]
        Pattern pattern = Pattern.compile("(\\S+)\\s+(\\S+)\\s+(\\S+)(?:\\s+\"([^\"]*)\")?");
        Matcher matcher = pattern.matcher(args.trim());
        if (!matcher.find()) {
            throw new IllegalArgumentException("insert-before命令格式错误，应为: insert-before <tag> <newId> <targetId> [\"text\"]");
        }

        String tagName = matcher.group(1);
        String newId = matcher.group(2);
        String targetId = matcher.group(3);
        String text = matcher.group(4);

        workspace.executeCommand(new InsertBeforeCommand(tagName, newId, targetId, text));
        System.out.println("元素已插入");
    }

    private void handleAppendChild(String args, Workspace workspace) throws Exception {
        // append-child <tag> <newId> <parentId> ["text"]
        Pattern pattern = Pattern.compile("(\\S+)\\s+(\\S+)\\s+(\\S+)(?:\\s+\"([^\"]*)\")?");
        Matcher matcher = pattern.matcher(args.trim());
        if (!matcher.find()) {
            throw new IllegalArgumentException("append-child命令格式错误，应为: append-child <tag> <newId> <parentId> [\"text\"]");
        }

        String tagName = matcher.group(1);
        String newId = matcher.group(2);
        String parentId = matcher.group(3);
        String text = matcher.group(4);

        workspace.executeCommand(new AppendChildCommand(tagName, newId, parentId, text));
        System.out.println("子元素已追加");
    }

    private void handleEditId(String args, Workspace workspace) throws Exception {
        // edit-id <oldId> <newId>
        String[] parts = args.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("edit-id命令格式错误，应为: edit-id <oldId> <newId>");
        }

        workspace.executeCommand(new EditIdCommand(parts[0], parts[1]));
        System.out.println("元素ID已修改");
    }

    private void handleEditText(String args, Workspace workspace) throws Exception {
        // edit-text <elementId> ["text"]
        Pattern pattern = Pattern.compile("(\\S+)(?:\\s+\"([^\"]*)\")?");
        Matcher matcher = pattern.matcher(args.trim());
        if (!matcher.find()) {
            throw new IllegalArgumentException("edit-text命令格式错误，应为: edit-text <elementId> [\"text\"]");
        }

        String elementId = matcher.group(1);
        String text = matcher.group(2);

        workspace.executeCommand(new EditTextCommand(elementId, text));
        System.out.println("元素文本已修改");
    }

    private void handleDelete(String args, Workspace workspace) throws Exception {
        // delete <elementId>
        String elementId = args.trim();
        if (elementId.isEmpty()) {
            throw new IllegalArgumentException("delete命令需要元素ID参数");
        }

        workspace.executeCommand(new DeleteCommand(elementId));
        System.out.println("元素已删除");
    }

    private void handleXmlTree(String args, Workspace workspace) throws Exception {
        // xml-tree [file]
        String filePath = args.trim();
        if (filePath.isEmpty()) {
            // 显示当前活动文件
            workspace.executeCommand(new XmlTreeCommand());
        } else {
            // 显示指定文件
            org.example.editor.Editor editor = workspace.getEditor(filePath);
            if (editor == null) {
                throw new IllegalArgumentException("文件未打开: " + filePath);
            }
            if (!(editor instanceof org.example.editor.xml.XmlEditor)) {
                throw new IllegalArgumentException("文件不是XML文件: " + filePath);
            }
            org.example.editor.xml.XmlEditor xmlEditor = (org.example.editor.xml.XmlEditor) editor;
            System.out.println(xmlEditor.showTree());
        }
    }
}

