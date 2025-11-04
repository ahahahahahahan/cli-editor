package org.example.memento;

import org.example.editor.Editor;
import org.example.editor.EditorType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作区备忘录
 */
public class WorkspaceMemento {
    private List<String> openFiles;
    private String activeFile;
    private Map<String, Boolean> modifiedStatus;
    private Map<String, EditorType> editorTypes;
    private boolean loggingEnabled;

    public WorkspaceMemento() {
        this.openFiles = new ArrayList<>();
        this.modifiedStatus = new HashMap<>();
        this.editorTypes = new HashMap<>();
        this.loggingEnabled = false;
    }

    public List<String> getOpenFiles() {
        return new ArrayList<>(openFiles);
    }

    public void setOpenFiles(List<String> openFiles) {
        this.openFiles = new ArrayList<>(openFiles);
    }

    public String getActiveFile() {
        return activeFile;
    }

    public void setActiveFile(String activeFile) {
        this.activeFile = activeFile;
    }

    public Map<String, Boolean> getModifiedStatus() {
        return new HashMap<>(modifiedStatus);
    }

    public void setModifiedStatus(Map<String, Boolean> modifiedStatus) {
        this.modifiedStatus = new HashMap<>(modifiedStatus);
    }

    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    public void setLoggingEnabled(boolean loggingEnabled) {
        this.loggingEnabled = loggingEnabled;
    }

    /**
     * 获取编辑器类型映射
     * @return 编辑器类型映射
     */
    public Map<String, EditorType> getEditorTypes() {
        return new HashMap<>(editorTypes);
    }

    /**
     * 设置编辑器类型映射
     * @param editorTypes 编辑器类型映射
     */
    public void setEditorTypes(Map<String, EditorType> editorTypes) {
        this.editorTypes = new HashMap<>(editorTypes);
    }

    /**
     * 获取指定文件的编辑器类型
     * @param filePath 文件路径
     * @return 编辑器类型，如果不存在则返回null
     */
    public EditorType getEditorType(String filePath) {
        return editorTypes.get(filePath);
    }

    /**
     * 设置指定文件的编辑器类型
     * @param filePath 文件路径
     * @param editorType 编辑器类型
     */
    public void setEditorType(String filePath, EditorType editorType) {
        this.editorTypes.put(filePath, editorType);
    }
}
