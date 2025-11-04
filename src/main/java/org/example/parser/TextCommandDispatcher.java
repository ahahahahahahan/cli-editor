package org.example.parser;

import org.example.command.*;
import org.example.editor.EditorType;
import org.example.logging.Logging;
import org.example.workspace.Workspace;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文本编辑器命令分发器
 * 处理适用于文本编辑器的命令
 */
public class TextCommandDispatcher implements CommandDispatcher {

    @Override
    public boolean canHandle(String command, EditorType editorType) {
        // 文本命令仅适用于文本编辑器
        if (editorType != EditorType.TEXT) {
            return false;
        }

        // 文本编辑命令列表
        return command.equals("append") ||
                command.equals("insert") ||
                command.equals("delete") ||
                command.equals("replace") ||
                command.equals("show");
    }

    @Override
    public boolean handleCommand(String command, String args, Workspace workspace,
                                 Scanner scanner, Logging logging) throws Exception {
        switch (command) {
            case "append":
                handleAppend(args, workspace);
                break;
            case "insert":
                handleInsert(args, workspace);
                break;
            case "delete":
                handleDelete(args, workspace);
                break;
            case "replace":
                handleReplace(args, workspace);
                break;
            case "show":
                handleShow(args, workspace);
                break;
            default:
                return false;
        }
        return true;
    }

    private void handleAppend(String args, Workspace workspace) throws Exception {
        String text = extractQuotedText(args);
        if (text == null) {
            throw new IllegalArgumentException("append命令需要文本参数，用双引号包裹");
        }
        workspace.executeCommand(new AppendCommand(text));
    }

    private void handleInsert(String args, Workspace workspace) throws Exception {
        Pattern pattern = Pattern.compile("(\\d+):(\\d+)\\s+\"(.+)\"");
        Matcher matcher = pattern.matcher(args);
        if (!matcher.find()) {
            throw new IllegalArgumentException("insert命令格式错误，应为: insert <line:col> \"text\"");
        }

        int line = Integer.parseInt(matcher.group(1));
        int col = Integer.parseInt(matcher.group(2));
        String text = matcher.group(3);

        workspace.executeCommand(new InsertCommand(line, col, text));
    }

    private void handleDelete(String args, Workspace workspace) throws Exception {
        String[] parts = args.trim().split("\\s+", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("delete命令格式错误，应为: delete <line:col> <len>");
        }

        String[] posParts = parts[0].split(":");
        if (posParts.length != 2) {
            throw new IllegalArgumentException("delete命令格式错误，应为: delete <line:col> <len>");
        }

        int line = Integer.parseInt(posParts[0]);
        int col = Integer.parseInt(posParts[1]);
        int len = Integer.parseInt(parts[1]);

        workspace.executeCommand(new DeleteCommand(line, col, len));
    }

    private void handleReplace(String args, Workspace workspace) throws Exception {
        Pattern pattern = Pattern.compile("(\\d+):(\\d+)\\s+(\\d+)\\s+\"(.+)\"");
        Matcher matcher = pattern.matcher(args);
        if (!matcher.find()) {
            throw new IllegalArgumentException("replace命令格式错误，应为: replace <line:col> <len> \"text\"");
        }

        int line = Integer.parseInt(matcher.group(1));
        int col = Integer.parseInt(matcher.group(2));
        int len = Integer.parseInt(matcher.group(3));
        String text = matcher.group(4);

        workspace.executeCommand(new ReplaceCommand(line, col, len, text));
    }

    private void handleShow(String args, Workspace workspace) throws Exception {
        Command command;
        if (args.isEmpty()) {
            command = new ShowCommand();
        } else {
            String[] parts = args.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("show命令格式错误，应为: show [start:end]");
            }
            int startLine = Integer.parseInt(parts[0]);
            int endLine = Integer.parseInt(parts[1]);
            command = new ShowCommand(startLine, endLine);
        }
        workspace.executeCommand(command);
    }

    private String extractQuotedText(String args) {
        if (args == null || args.trim().isEmpty()) {
            return null;
        }

        String trimmed = args.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return null;
    }
}

