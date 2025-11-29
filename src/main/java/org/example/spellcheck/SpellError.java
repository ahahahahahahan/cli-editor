package org.example.spellcheck;

import java.util.List;

/**
 * 拼写错误信息
 */
public class SpellError {
    private int line;
    private int column;
    private String word;
    private List<String> suggestions;

    public SpellError(int line, int column, String word, List<String> suggestions) {
        this.line = line;
        this.column = column;
        this.word = word;
        this.suggestions = suggestions;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public String getWord() {
        return word;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public String getSuggestion() {
        return suggestions != null && !suggestions.isEmpty() ? suggestions.get(0) : "";
    }
}

