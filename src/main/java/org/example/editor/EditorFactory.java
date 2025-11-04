package org.example.editor;

/**
 * 编辑器工厂：根据文件路径自动创建对应的编辑器实例，支持扩展新的编辑器类型
 */
public class EditorFactory {
    // 可选的全局偏好编辑器类型，指定默认创建类型
    private static EditorType preferredType = null;

    /**
     * 设置全局偏好的编辑器类型
     */
    public static void setPreferredType(EditorType type) {
        preferredType = type;
    }

    /**
     * 获取当前的全局偏好编辑器类型
     */
    public static EditorType getPreferredType() {
        return preferredType;
    }

    /**
     * 根据文件路径创建编辑器
     * @param filePath 文件路径
     * @return 编辑器实例
     */
    public static Editor createEditor(String filePath) {
        EditorType type = preferredType != null ? preferredType : EditorType.fromFilePath(filePath);

        switch (type) {
            case TEXT:
                return new TextEditor(filePath);

            case XML:
                // 将在Lab2实现：返回XMLEditor
                // return new XMLEditor(filePath);
                throw new UnsupportedOperationException(
                        "XML编辑器将在Lab2中实现。当前不支持XML类型。");

            default:
                // 目前先默认使用文本编辑器
                return new TextEditor(filePath);
        }
    }

    /**
     * 根据编辑器类型和文件路径创建编辑器
     * @param type 编辑器类型
     * @param filePath 文件路径
     * @return 编辑器实例
     */
    public static Editor createEditor(EditorType type, String filePath) {
        switch (type) {
            case TEXT:
                return new TextEditor(filePath);

            case XML:
                // Lab2扩展：返回XMLEditor
                throw new UnsupportedOperationException(
                        "XML编辑器将在Lab2中实现。当前不支持XML类型。");

            default:
                return new TextEditor(filePath);
        }
    }

    /**
     * 获取文件的编辑器类型
     * @param filePath 文件路径
     * @return 编辑器类型
     */
    public static EditorType getEditorType(String filePath) {
        return EditorType.fromFilePath(filePath);
    }
}
