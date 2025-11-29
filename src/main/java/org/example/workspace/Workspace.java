package org.example.workspace;

import org.example.editor.Editor;
import org.example.editor.EditorFactory;
import org.example.editor.EditorType;
import org.example.editor.TextEditor;
import org.example.observer.Event;
import org.example.observer.EventType;
import org.example.observer.Observable;
import org.example.observer.Observer;
import org.example.memento.WorkspaceMemento;
import org.example.command.Command;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工作区类：管理所有打开的以及当前操作的文件
 */
public class Workspace implements Observable {
    private Map<String, Editor> editors; // 文件路径 -> 编辑器
    private Map<String, EditorType> editorTypes; // 文件路径 -> 编辑器类型
    private String activeFilePath; // 当前活动文件路径
    private List<Observer> observers;
    private static final String STATE_FILE = ".workspace_state.txt";

    public Workspace() {
        this.editors = new ConcurrentHashMap<>();
        this.editorTypes = new ConcurrentHashMap<>();
        this.observers = new ArrayList<>();
        this.activeFilePath = null;
    }

    /**
     * 加载文件
     */
    public void loadFile(String filePath) throws IOException {
        File file = new File(filePath);
        Editor editor;

        if (file.exists()) {
            // 文件已存在，读取内容
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            new FileInputStream(file),
                            StandardCharsets.UTF_8
                    )
            )) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (content.length() > 0) {
                        content.append("\n");
                    }
                    content.append(line);
                }
            }

            // 使用工厂创建编辑器
            editor = EditorFactory.createEditor(filePath);
            editor.loadContent(content.toString());

            // 保存编辑器类型
            EditorType editorType = EditorFactory.getEditorType(filePath);
            editorTypes.put(filePath, editorType);

            // 检查第一行是否是 # log（仅对文本编辑器）
            if (editor instanceof TextEditor) {
                TextEditor textEditor = (TextEditor) editor;
                if (textEditor.getLineCount() > 0) {
                    String firstLine = textEditor.getLine(1);
                    if (firstLine != null && firstLine.trim().equals("# log")) {
                        // 文件加载后，通知观察者处理日志启用（通过事件）
                        // Logging会监听FILE_LOADED事件，检查文件首行并自动启用日志
                    }
                }
            }
        } else {
            // 文件不存在，使用工厂创建新文件
            editor = EditorFactory.createEditor(filePath);
            editor.setModified(true);

            // 保存编辑器类型
            EditorType editorType = EditorFactory.getEditorType(filePath);
            editorTypes.put(filePath, editorType);
        }

        editors.put(filePath, editor);
        activeFilePath = filePath;

        notifyObservers(new Event(EventType.FILE_LOADED, null, filePath));
    }

    /**
     * 保存文件
     */
    public void saveFile(String filePath) throws IOException {
        Editor editor = editors.get(filePath);
        if (editor == null) {
            throw new IllegalArgumentException("文件未打开: " + filePath);
        }

        File file = new File(filePath);
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file),
                        StandardCharsets.UTF_8
                )
        )) {
            writer.print(editor.getContent());
        }

        editor.setModified(false);
        notifyObservers(new Event(EventType.FILE_SAVED, null, filePath));
    }

    /**
     * 保存所有文件
     */
    public void saveAll() throws IOException {
        for (String filePath : editors.keySet()) {
            saveFile(filePath);
        }
    }

    /**
     * 创建新缓冲区
     */
    public void createBuffer(String filePath, boolean withLog) {
        // 使用工厂创建编辑器
        Editor editor = EditorFactory.createEditor(filePath);

        // 保存编辑器类型
        EditorType editorType = EditorFactory.getEditorType(filePath);
        editorTypes.put(filePath, editorType);

        // 对文本编辑器支持# log
        if (editor instanceof TextEditor) {
            if (withLog) {
                editor.append("# log");
            }
        }
        // XML编辑器已经初始化了空结构，不需要额外处理

        editor.setModified(true);
        editors.put(filePath, editor);
        activeFilePath = filePath;

        if (withLog) {
            notifyObservers(new Event(EventType.FILE_LOADED, null, filePath));
        } else {
            // 即使没有withLog，也需要通知观察者（用于统计模块等）
            notifyObservers(new Event(EventType.FILE_LOADED, null, filePath));
        }
    }

    /**
     * 关闭文件
     */
    public void closeFile(String filePath) {
        Editor editor = editors.remove(filePath);
        if (editor == null) {
            return;
        }

        // 同时移除编辑器类型
        editorTypes.remove(filePath);

        notifyObservers(new Event(EventType.FILE_CLOSED, null, filePath));

        // 如果关闭的是当前活动文件，切换到其他文件
        if (filePath.equals(activeFilePath)) {
            if (!editors.isEmpty()) {
                // 切换到最近使用的文件（可以是任意一个）
                activeFilePath = editors.keySet().iterator().next();
            } else {
                activeFilePath = null;
            }
        }
    }

    /**
     * 切换活动文件
     */
    public void switchActiveFile(String filePath) {
        if (!editors.containsKey(filePath)) {
            throw new IllegalArgumentException("文件未打开: " + filePath);
        }
        activeFilePath = filePath;
    }

    /**
     * 获取当前活动编辑器
     */
    public Editor getActiveEditor() {
        if (activeFilePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        return editors.get(activeFilePath);
    }

    /**
     * 获取指定文件的编辑器
     */
    public Editor getEditor(String filePath) {
        return editors.get(filePath);
    }

    /**
     * 获取所有打开的文件列表
     */
    public List<String> getOpenFiles() {
        return new ArrayList<>(editors.keySet());
    }

    /**
     * 获取当前活动文件路径
     */
    public String getActiveFilePath() {
        return activeFilePath;
    }

    /**
     * 检查文件是否已修改
     */
    public boolean isModified(String filePath) {
        Editor editor = editors.get(filePath);
        return editor != null && editor.isModified();
    }

    /**
     * 获取指定文件的编辑器类型
     * @param filePath 文件路径
     * @return 编辑器类型，如果文件未打开则返回null
     */
    public EditorType getEditorType(String filePath) {
        return editorTypes.get(filePath);
    }

    /**
     * 获取当前活动文件的编辑器类型
     * @return 编辑器类型，如果没有活动文件则返回null
     */
    public EditorType getActiveEditorType() {
        if (activeFilePath == null) {
            return null;
        }
        return editorTypes.get(activeFilePath);
    }

    /**
     * 执行命令（在当前活动文件上）
     */
    public void executeCommand(Command command) {
        if (activeFilePath == null) {
            throw new IllegalStateException("没有活动文件");
        }

        Editor editor = getActiveEditor();
        Command executedCommand = editor.executeCommand(command);

        notifyObservers(new Event(EventType.COMMAND_EXECUTED, executedCommand, activeFilePath));

        if (executedCommand instanceof org.example.command.UndoableCommand) {
            notifyObservers(new Event(EventType.FILE_MODIFIED, executedCommand, activeFilePath));
        }
    }

    /**
     * 撤销操作
     */
    public void undo() {
        if (activeFilePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        getActiveEditor().undo();
        notifyObservers(new Event(EventType.FILE_MODIFIED, null, activeFilePath));
    }

    /**
     * 重做操作
     */
    public void redo() {
        if (activeFilePath == null) {
            throw new IllegalStateException("没有活动文件");
        }
        getActiveEditor().redo();
        notifyObservers(new Event(EventType.FILE_MODIFIED, null, activeFilePath));
    }

    /**
     * 保存工作区状态
     */
    public void saveState() {
        WorkspaceMemento memento = createMemento();
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(STATE_FILE),
                        StandardCharsets.UTF_8
                )
        )) {
            writer.println("activeFile=" + (memento.getActiveFile() != null ? memento.getActiveFile() : ""));

            for (String filePath : memento.getOpenFiles()) {
                writer.println("file=" + filePath);
                writer.println("modified=" + memento.getModifiedStatus().getOrDefault(filePath, false));
                // 保存编辑器类型
                EditorType editorType = memento.getEditorType(filePath);
                if (editorType != null) {
                    writer.println("editorType=" + editorType.name());
                }
            }
        } catch (IOException e) {
            // 保存失败不影响程序运行
            System.err.println("警告: 无法保存工作区状态: " + e.getMessage());
        }
    }

    /**
     * 恢复工作区状态
     */
    public void restoreState() {
        File stateFile = new File(STATE_FILE);
        if (!stateFile.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(stateFile),
                        StandardCharsets.UTF_8
                )
        )) {
            String activeFile = null;
            Map<String, Boolean> modifiedStatus = new HashMap<>();
            Map<String, EditorType> savedEditorTypes = new HashMap<>();
            List<String> openFiles = new ArrayList<>();
            String currentFilePath = null;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("activeFile=")) {
                    activeFile = line.substring("activeFile=".length());
                    if (activeFile.isEmpty()) {
                        activeFile = null;
                    }
                } else if (line.startsWith("file=")) {
                    currentFilePath = line.substring("file=".length());
                    openFiles.add(currentFilePath);
                } else if (line.startsWith("modified=")) {
                    boolean modified = Boolean.parseBoolean(line.substring("modified=".length()));
                    if (currentFilePath != null) {
                        modifiedStatus.put(currentFilePath, modified);
                    }
                } else if (line.startsWith("editorType=")) {
                    String editorTypeName = line.substring("editorType=".length());
                    EditorType editorType = EditorType.fromName(editorTypeName);
                    if (editorType != null && currentFilePath != null) {
                        savedEditorTypes.put(currentFilePath, editorType);
                    }
                }
            }

            // 恢复打开的文件
            for (String filePath : openFiles) {
                try {
                    loadFile(filePath);
                    if (modifiedStatus.containsKey(filePath)) {
                        editors.get(filePath).setModified(modifiedStatus.get(filePath));
                    }
                    // 恢复编辑器类型（如果保存的类型与当前类型不一致，使用保存的类型）
                    // 注意：loadFile已经根据文件后缀设置了编辑器类型，这里主要用于兼容旧版本
                    // 当前不实现编辑器类型切换逻辑，因为在Lab2中，编辑器类型是根据文件后缀自动确定的
                    // 保存的编辑器类型信息主要用于兼容性检查和未来扩展
                } catch (IOException e) {
                    // 文件不存在或无法读取，跳过
                }
            }

            // 恢复活动文件
            if (activeFile != null && editors.containsKey(activeFile)) {
                activeFilePath = activeFile;
            }

        } catch (IOException e) {
            // 恢复失败不影响程序运行
        }
    }

    /**
     * 创建备忘录
     */
    private WorkspaceMemento createMemento() {
        WorkspaceMemento memento = new WorkspaceMemento();
        memento.setOpenFiles(new ArrayList<>(editors.keySet()));
        memento.setActiveFile(activeFilePath);

        Map<String, Boolean> modifiedStatus = new HashMap<>();
        for (Map.Entry<String, Editor> entry : editors.entrySet()) {
            modifiedStatus.put(entry.getKey(), entry.getValue().isModified());
        }
        memento.setModifiedStatus(modifiedStatus);

        // 保存编辑器类型
        memento.setEditorTypes(new HashMap<>(editorTypes));

        return memento;
    }

    // Observable接口实现
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Event event) {
        for (Observer observer : observers) {
            try {
                observer.onEvent(event);
            } catch (Exception e) {
                // 观察者处理失败不影响主流程
                System.err.println("警告: 观察者处理事件失败: " + e.getMessage());
            }
        }
    }
}
