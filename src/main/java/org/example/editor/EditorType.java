package org.example.editor;

/**
 * 编辑器类型枚举
 * 用于标识不同的编辑器类型
 */
public enum EditorType {
    /**
     * 文本编辑器 - 用于.txt文件
     */
    TEXT("txt"),

    /**
     * XML编辑器 - 用于.xml文件
     */
    XML("xml");

    private final String fileExtension;

    EditorType(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    /**
     * 获取文件扩展名
     */
    public String getFileExtension() {
        return fileExtension;
    }

    /**
     * 根据文件扩展名获取编辑器类型
     * @param filePath 文件路径
     * @return 编辑器类型，如果无法识别则返回TEXT作为默认值
     */
    public static EditorType fromFilePath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return TEXT; // 默认返回文本编辑器
        }

        int lastDot = filePath.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filePath.length() - 1) {
            return TEXT; // 没有扩展名，默认文本编辑器
        }

        String extension = filePath.substring(lastDot + 1).toLowerCase();

        for (EditorType type : values()) {
            if (type.fileExtension.equals(extension)) {
                return type;
            }
        }

        return TEXT; // 未识别的扩展名，默认文本编辑器
    }

    /**
     * 根据字符串名称获取编辑器类型
     * @param name 类型名称（不区分大小写）
     * @return 编辑器类型，如果无法识别则返回null
     */
    public static EditorType fromName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }

        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

