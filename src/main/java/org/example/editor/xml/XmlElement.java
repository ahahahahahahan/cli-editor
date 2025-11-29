package org.example.editor.xml;

import java.util.*;

/**
 * XML元素类（组合模式）
 * 表示XML树形结构中的一个节点
 */
public class XmlElement {
    private String tagName;
    private String id;
    private Map<String, String> attributes;
    private String text;
    private List<XmlElement> children;
    private XmlElement parent;

    public XmlElement(String tagName, String id) {
        this.tagName = tagName;
        this.id = id;
        this.attributes = new HashMap<>();
        this.text = "";
        this.children = new ArrayList<>();
        this.parent = null;
        if (id != null && !id.isEmpty()) {
            this.attributes.put("id", id);
        }
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        if (id != null && !id.isEmpty()) {
            this.attributes.put("id", id);
        } else {
            this.attributes.remove("id");
        }
    }

    public Map<String, String> getAttributes() {
        return new HashMap<>(attributes);
    }

    public void setAttribute(String key, String value) {
        if ("id".equals(key)) {
            this.id = value;
        }
        this.attributes.put(key, value);
    }

    public String getAttribute(String key) {
        return attributes.get(key);
    }

    public void removeAttribute(String key) {
        if ("id".equals(key)) {
            this.id = null;
        }
        attributes.remove(key);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text != null ? text : "";
    }

    public List<XmlElement> getChildren() {
        return new ArrayList<>(children);
    }

    public void addChild(XmlElement child) {
        if (child != null) {
            child.setParent(this);
            children.add(child);
        }
    }

    public void insertChild(int index, XmlElement child) {
        if (child != null) {
            child.setParent(this);
            children.add(index, child);
        }
    }

    public void removeChild(XmlElement child) {
        if (child != null) {
            child.setParent(null);
            children.remove(child);
        }
    }

    public XmlElement getParent() {
        return parent;
    }

    public void setParent(XmlElement parent) {
        this.parent = parent;
    }

    public boolean isRoot() {
        return parent == null;
    }

    /**
     * 查找子元素（递归）
     */
    public XmlElement findElementById(String id) {
        if (this.id != null && this.id.equals(id)) {
            return this;
        }
        for (XmlElement child : children) {
            XmlElement found = child.findElementById(id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /**
     * 获取所有后代元素的ID（用于验证ID唯一性）
     */
    public Set<String> getAllIds() {
        Set<String> ids = new HashSet<>();
        if (this.id != null && !this.id.isEmpty()) {
            ids.add(this.id);
        }
        for (XmlElement child : children) {
            ids.addAll(child.getAllIds());
        }
        return ids;
    }

    /**
     * 序列化为XML字符串
     */
    public String toXmlString(int indent) {
        StringBuilder sb = new StringBuilder();
        String indentStr = "    ".repeat(indent);

        // 开始标签
        sb.append(indentStr).append("<").append(tagName);
        for (Map.Entry<String, String> attr : attributes.entrySet()) {
            sb.append(" ").append(attr.getKey()).append("=\"").append(escapeXml(attr.getValue())).append("\"");
        }
        sb.append(">");

        // 文本内容
        if (text != null && !text.isEmpty()) {
            sb.append(escapeXml(text));
        }

        // 子元素
        if (!children.isEmpty()) {
            sb.append("\n");
            for (XmlElement child : children) {
                sb.append(child.toXmlString(indent + 1)).append("\n");
            }
            sb.append(indentStr);
        }

        // 结束标签
        sb.append("</").append(tagName).append(">");

        return sb.toString();
    }

    private String escapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

