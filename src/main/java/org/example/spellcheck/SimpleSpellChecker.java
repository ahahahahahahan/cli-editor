package org.example.spellcheck;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 简单的拼写检查器实现（用于测试或离线场景）
 * 使用简单的字典匹配
 */
public class SimpleSpellChecker implements SpellChecker {
    // 简单的英文单词字典（仅用于演示）
    private static final Set<String> DICTIONARY = new HashSet<>(Arrays.asList(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
            "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
            "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
            "or", "an", "will", "my", "one", "all", "would", "there", "their",
            "everyday", "italian", "giada", "laurentiis", "harry", "potter", "rowling",
            "book", "title", "author", "year", "price", "category", "cooking", "children"
    ));

    @Override
    public List<SpellError> check(String text) {
        List<SpellError> errors = new ArrayList<>();

        String[] lines = text.split("\n", -1);
        for (int lineNum = 0; lineNum < lines.length; lineNum++) {
            String line = lines[lineNum];
            String[] words = line.split("\\W+"); // 按非单词字符分割

            int col = 1;
            for (String word : words) {
                if (word.isEmpty()) {
                    continue;
                }

                String lowerWord = word.toLowerCase();
                // 简单的拼写检查：如果单词不在字典中，且长度>2，认为是错误
                if (word.length() > 2 && !DICTIONARY.contains(lowerWord) && 
                    !isNumber(word) && !isAllCaps(word)) {
                    // 生成简单的建议（首字母大写版本）
                    List<String> suggestions = new ArrayList<>();
                    if (Character.isUpperCase(word.charAt(0))) {
                        suggestions.add(Character.toLowerCase(word.charAt(0)) + word.substring(1));
                    }
                    suggestions.add(word.toLowerCase());

                    // 查找单词在行中的位置
                    int wordPos = line.indexOf(word, col - 1);
                    if (wordPos >= 0) {
                        errors.add(new SpellError(lineNum + 1, wordPos + 1, word, suggestions));
                    }
                }

                // 更新列位置（简化处理）
                col += word.length() + 1;
            }
        }

        return errors;
    }

    private boolean isNumber(String word) {
        try {
            Double.parseDouble(word);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isAllCaps(String word) {
        return word.equals(word.toUpperCase()) && word.length() > 1;
    }
}

