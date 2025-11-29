package org.example.editor.xml;

import org.example.command.Command;
import org.example.command.UndoableCommand;
import org.example.editor.Editor;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Stack;

/**
 * XML编辑器实现
 * 使用DOM树结构存储XML内容
 */
public class XmlEditor implements Editor {
    private XmlElement root;
    private Map<String, XmlElement> idMap; // id -> element 映射
    private String filePath;
    private boolean modified;
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;

    public XmlEditor(String filePath) {
        this.filePath = filePath;
        this.idMap = new HashMap<>();
        this.modified = false;
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        // 初始化空XML结构
        this.root = new XmlElement("root", "root");
        idMap.put("root", root);
    }

    @Override
    public void append(String text) {
        // XML编辑器不支持append操作
        throw new UnsupportedOperationException("XML编辑器不支持append操作");
    }

    @Override
    public void insert(int line, int col, String text) throws IllegalArgumentException {
        // XML编辑器不支持基于行列的insert操作
        throw new UnsupportedOperationException("XML编辑器不支持基于行列的insert操作");
    }

    @Override
    public void delete(int line, int col, int len) throws IllegalArgumentException {
        // XML编辑器不支持基于行列的delete操作
        throw new UnsupportedOperationException("XML编辑器不支持基于行列的delete操作");
    }

    @Override
    public void replace(int line, int col, int len, String text) throws IllegalArgumentException {
        // XML编辑器不支持基于行列的replace操作
        throw new UnsupportedOperationException("XML编辑器不支持基于行列的replace操作");
    }

    @Override
    public String show(int startLine, int endLine) {
        // XML编辑器不支持基于行的show操作
        return show();
    }

    @Override
    public String show() {
        if (root == null) {
            return "";
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + root.toXmlString(0);
    }

    @Override
    public String getContent() {
        return show();
    }

    @Override
    public void loadContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            // 空内容，初始化空结构
            this.root = new XmlElement("root", "root");
            idMap.clear();
            idMap.put("root", root);
            modified = false;
            return;
        }

        // 解析XML内容
        try {
            parseXml(content);
            modified = false;
        } catch (Exception e) {
            throw new IllegalArgumentException("XML解析失败: " + e.getMessage());
        }
    }

    @Override
    public Command executeCommand(Command command) {
        if (command instanceof UndoableCommand) {
            UndoableCommand undoableCmd = (UndoableCommand) command;
            undoableCmd.execute(this);
            undoStack.push(undoableCmd);
            redoStack.clear();
            return undoableCmd;
        } else {
            command.execute(this);
            return command;
        }
    }

    @Override
    public void undo() {
        if (canUndo()) {
            Command command = undoStack.pop();
            if (command instanceof UndoableCommand) {
                ((UndoableCommand) command).undo(this);
                redoStack.push(command);
            }
        }
    }

    @Override
    public void redo() {
        if (canRedo()) {
            Command command = redoStack.pop();
            if (command instanceof UndoableCommand) {
                ((UndoableCommand) command).execute(this);
                undoStack.push(command);
            }
        }
    }

    @Override
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    @Override
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    @Override
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void setModified(boolean modified) {
        this.modified = modified;
    }

    @Override
    public boolean isModified() {
        return modified;
    }

    @Override
    public int getLineCount() {
        // XML编辑器不支持行数概念
        return 0;
    }

    // ========== XML特定方法 ==========

    public XmlElement getRoot() {
        return root;
    }

    public XmlElement findElementById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return idMap.get(id);
    }

    public void registerElement(XmlElement element) {
        if (element != null && element.getId() != null && !element.getId().isEmpty()) {
            idMap.put(element.getId(), element);
        }
    }

    public void unregisterElement(String id) {
        if (id != null && !id.isEmpty()) {
            idMap.remove(id);
        }
    }

    public Set<String> getAllIds() {
        return new HashSet<>(idMap.keySet());
    }

    public void markModified() {
        this.modified = true;
    }

    /**
     * 显示XML树形结构
     */
    public String showTree() {
        if (root == null) {
            return "";
        }
        return buildTreeString(root, "", true);
    }

    private String buildTreeString(XmlElement element, String prefix, boolean isLast) {
        StringBuilder sb = new StringBuilder();

        // 当前元素
        sb.append(prefix).append(isLast ? "└── " : "├── ");
        sb.append(element.getTagName());

        // 属性
        Map<String, String> attrs = element.getAttributes();
        if (!attrs.isEmpty()) {
            List<String> attrList = new ArrayList<>();
            for (Map.Entry<String, String> attr : attrs.entrySet()) {
                attrList.add(attr.getKey() + "=\"" + attr.getValue() + "\"");
            }
            sb.append(" [").append(String.join(", ", attrList)).append("]");
        }
        sb.append("\n");

        // 文本内容
        if (element.getText() != null && !element.getText().isEmpty()) {
            String textPrefix = prefix + (isLast ? "    " : "│   ");
            sb.append(textPrefix).append("└── \"").append(element.getText()).append("\"\n");
        }

        // 子元素
        List<XmlElement> children = element.getChildren();
        for (int i = 0; i < children.size(); i++) {
            boolean last = (i == children.size() - 1);
            String childPrefix = prefix + (isLast ? "    " : "│   ");
            sb.append(buildTreeString(children.get(i), childPrefix, last));
        }

        return sb.toString();
    }

    /**
     * 解析XML内容
     */
    private void parseXml(String content) {
        // 移除XML声明
        content = content.replaceFirst("<\\?xml[^>]*\\?>", "").trim();

        // 移除首行的 # log 注释（如果存在）
        if (content.startsWith("# log")) {
            int newlineIndex = content.indexOf('\n');
            if (newlineIndex >= 0) {
                content = content.substring(newlineIndex + 1).trim();
            } else {
                content = "";
            }
        }

        if (content.isEmpty()) {
            this.root = new XmlElement("root", "root");
            idMap.clear();
            idMap.put("root", root);
            return;
        }

        // 简单的XML解析（使用正则表达式）
        // 注意：这是一个简化实现，仅用于实验
        Pattern tagPattern = Pattern.compile("<([^/>]+?)(?:\\s+([^>]*))?>(.*?)</\\1>", Pattern.DOTALL);

        // 解析根元素
        Matcher matcher = tagPattern.matcher(content);
        if (matcher.find()) {
            String tagName = matcher.group(1).trim();
            String attrsStr = matcher.group(2);
            String innerContent = matcher.group(3);

            XmlElement rootElement = parseElement(tagName, attrsStr, innerContent);
            this.root = rootElement;
            idMap.clear();
            buildIdMap(rootElement);
        } else {
            throw new IllegalArgumentException("无法解析XML根元素");
        }
    }

    private XmlElement parseElement(String tagName, String attrsStr, String innerContent) {
        // 解析属性
        Map<String, String> attributes = parseAttributes(attrsStr);
        String id = attributes.get("id");
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("XML元素必须包含id属性: " + tagName);
        }

        XmlElement element = new XmlElement(tagName, id);
        for (Map.Entry<String, String> attr : attributes.entrySet()) {
            if (!"id".equals(attr.getKey())) {
                element.setAttribute(attr.getKey(), attr.getValue());
            }
        }

        // 解析文本和子元素
        if (innerContent != null && !innerContent.trim().isEmpty()) {
            String trimmed = innerContent.trim();
            // 检查是否包含子元素
            if (trimmed.startsWith("<")) {
                // 包含子元素
                parseChildren(trimmed, element);
            } else {
                // 纯文本内容
                element.setText(unescapeXml(trimmed));
            }
        }

        return element;
    }

    private void parseChildren(String content, XmlElement parent) {
        Pattern tagPattern = Pattern.compile("<([^/>]+?)(?:\\s+([^>]*))?>(.*?)</\\1>", Pattern.DOTALL);
        Pattern selfClosingPattern = Pattern.compile("<([^/>]+?)(?:\\s+([^>]*))?/>", Pattern.DOTALL);

        int pos = 0;
        while (pos < content.length()) {
            // 跳过空白
            while (pos < content.length() && Character.isWhitespace(content.charAt(pos))) {
                pos++;
            }
            if (pos >= content.length()) {
                break;
            }

            // 尝试匹配自闭合标签
            Matcher selfClosingMatcher = selfClosingPattern.matcher(content);
            selfClosingMatcher.region(pos, content.length());
            if (selfClosingMatcher.lookingAt()) {
                String tagName = selfClosingMatcher.group(1).trim();
                String attrsStr = selfClosingMatcher.group(2);
                XmlElement child = parseElement(tagName, attrsStr, null);
                parent.addChild(child);
                pos = selfClosingMatcher.end();
                continue;
            }

            // 尝试匹配普通标签
            Matcher tagMatcher = tagPattern.matcher(content);
            tagMatcher.region(pos, content.length());
            if (tagMatcher.lookingAt()) {
                String tagName = tagMatcher.group(1).trim();
                String attrsStr = tagMatcher.group(2);
                String innerContent = tagMatcher.group(3);
                XmlElement child = parseElement(tagName, attrsStr, innerContent);
                parent.addChild(child);
                pos = tagMatcher.end();
            } else {
                // 无法解析，可能是文本内容
                int nextTag = content.indexOf('<', pos);
                if (nextTag > pos) {
                    String text = content.substring(pos, nextTag).trim();
                    if (!text.isEmpty()) {
                        parent.setText(unescapeXml(text));
                    }
                    pos = nextTag;
                } else {
                    break;
                }
            }
        }
    }

    private Map<String, String> parseAttributes(String attrsStr) {
        Map<String, String> attributes = new HashMap<>();
        if (attrsStr == null || attrsStr.trim().isEmpty()) {
            return attributes;
        }

        Pattern attrPattern = Pattern.compile("(\\w+)=\"([^\"]+)\"");
        Matcher matcher = attrPattern.matcher(attrsStr);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            attributes.put(key, value);
        }

        return attributes;
    }

    private void buildIdMap(XmlElement element) {
        if (element.getId() != null && !element.getId().isEmpty()) {
            idMap.put(element.getId(), element);
        }
        for (XmlElement child : element.getChildren()) {
            buildIdMap(child);
        }
    }

    private String unescapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&apos;", "'");
    }
}

