package com.asiainfo.aiagent.knowledge.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class TextParser {

    private List<String> contentLevelPattern;
    private boolean withFilter;
    private int limit;

    private static  List<String>  TITLE_SPECIAL_CHARACTERS_LIST = List.of("#", "\n", "\r", "\\s");


    public TextParser(List<String> contentLevelPattern, boolean withFilter, int limit) {
        this.contentLevelPattern = contentLevelPattern;
        this.withFilter = withFilter;
        this.limit = limit;
    }

    private  List<String> postHandlerParagraph(String content, boolean withFilter, int limit) {
        String[] splitList = content.split("\n");
        List<String> result = new ArrayList<>();
        StringBuilder tempChar = new StringBuilder();
        for (String split : splitList) {
            if (tempChar.length() + split.length() > limit) {
                result.add(tempChar.toString());
                tempChar = new StringBuilder();
            }
            tempChar.append(split).append("\n");
        }
        if (tempChar.length() > 0) {
            result.add(tempChar.toString());
        }
        String pattern = "[\\S\\s]{1," + limit + "}";
        List<String> s = result.stream()
                .flatMap(row -> Pattern.compile(pattern).matcher(row).results().map(MatchResult::group))
                .map(row -> withFilter ? filterSpecialChar(row) : row)
                .collect(Collectors.toList());
        return s;
    }
    private  String filterSpecialChar(String content) {
        Map<Pattern, String> replaceMap = new HashMap<>();
        replaceMap.put(Pattern.compile("\n+"), "\n");
        replaceMap.put(Pattern.compile(" +"), " ");
        replaceMap.put(Pattern.compile("#+"), "");
        replaceMap.put(Pattern.compile("\t+"), "");
        for (Map.Entry<Pattern, String> entry : replaceMap.entrySet()) {
            content = entry.getKey().matcher(content).replaceAll(entry.getValue());
        }
        return content;
    }
    public  List<Map<String, Object>> parse(String text) {
        text = text.replace("\r\n", "\n").replace("\r", "\n").replace("\0", "");
        List<Map<String, Object>> resultTree = parseToTree(text, 0);
        List<Map<String, Object>> result = resultTreeToParagraph(resultTree, new ArrayList<>(), new ArrayList<>());
        return result.stream()
                .map(this::postResetParagraph)
                .filter(p -> p.containsKey("content") && !((String) p.get("content")).trim().isEmpty())
                .collect(Collectors.toList());
    }
    private  Map<String, Object> subTitle(Map<String, Object> paragraph) {
        if ("title".equals(paragraph.get("title"))) {
            String title = (String) paragraph.get("title");
            if (title.length() > 255) {
                return new HashMap<>(Map.ofEntries(
                        Map.entry("title", title.substring(0, 255)),
                        Map.entry("content", title.substring(255) + (String) paragraph.get("content"))
                ));
            }
        }
        return paragraph;
    }
    public  Map<String, Object> filterTitleSpecialCharacters(Map<String, Object> paragraph) {
        String title = (String) paragraph.getOrDefault("title", "");
        for (String specialChar : TITLE_SPECIAL_CHARACTERS_LIST) {
            title = title.replace(specialChar, "");
        }
        Map<String, Object> updatedParagraph = new HashMap<>(paragraph);
        updatedParagraph.put("title", title);
        return updatedParagraph;
    }

    public  List<Map<String, Object>> parseTitleLevel(String text, List<String> contentLevelPattern, int index) {
        if (contentLevelPattern.size() == index) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> result = parseLevel(text, contentLevelPattern.get(index));
        if (result.isEmpty() && contentLevelPattern.size() > index + 1) {
            return parseTitleLevel(text, contentLevelPattern, index + 1);
        }
        return result;
    }

    public  List<Map<String, Object>> resultTreeToParagraph(List<Map<String, Object>> resultTree, List<Map<String, Object>> result, List<String> parentChain) {
        for (Map<String, Object> item : resultTree) {
            if ("block".equals(item.get("state"))) {
                result.add(Map.of("title", String.join(" ", parentChain), "content", item.get("content")));
            }
            List<Map<String, Object>> children = (List<Map<String, Object>>) item.get("children");
            if (children != null && !children.isEmpty()) {
                resultTreeToParagraph(children, result, List.copyOf(parentChain));
            }
        }
        return result;
    }

//        public  List<Map<String, Object>> parseLevel(String text, String pattern) {
//            List<Map<String, Object>> levelContentList = new ArrayList<>();
//            Pattern compiledPattern = Pattern.compile(pattern);
//            Matcher matcher = compiledPattern.matcher(text);
//            while (matcher.find()) {
//                String match = matcher.group();
//                Map<String, Object> treeObj = toTreeObj(match.substring(0, Math.min(match.length(), 255)), "title");
//                levelContentList.add(filterSpecialSymbol(treeObj));
//            }
//            return levelContentList;
//        }

    public  Map<String, Object> toTreeObj(String content, String state) {
        return Map.of("content", content, "state", state);
    }

    public  Map<String, Object> filterSpecialSymbol(Map<String, Object> content) {
        Map<String, Object> filteredContent = new HashMap<>(content);
        filteredContent.put("content", removeSpecialSymbol((String) content.get("content")));
        return filteredContent;
    }

    private  String removeSpecialSymbol(String content) {
        return content;
    }

    private  Map<String, Object> contentIsNull(Map<String, Object> paragraph) {
        if ("title".equals(paragraph.get("title"))) {
            String title = (String) paragraph.get("title");
            String content = (String) paragraph.get("content");
            if ((content == null || StringUtils.isBlank(content)) && (title != null && title.length() > 0)) {
                return new HashMap<>(Map.ofEntries(
                        Map.entry("title", ""),
                        Map.entry("content", title)
                ));
            }
        }
        return paragraph;
    }

    private  Map<String, Object> toTreeObj(Object content, String state) {
        return new HashMap<>(Map.ofEntries(
                Map.entry("content", content),
                Map.entry("state", state)
        ));
    }
    private  Map<String, Object> getLevelBlock(String text, List<Map<String, Object>> levelContentList, int index, int cursor) {
        String startContent = (String) levelContentList.get(index).get("content");
        String nextContent = index + 1 < levelContentList.size() ? (String) levelContentList.get(index + 1).get("content") : null;
        int startIndex = text.indexOf(startContent, cursor);
        int endIndex = nextContent != null ? text.indexOf(nextContent, startIndex + 1) : text.length();
        return new HashMap<>(Map.ofEntries(
                Map.entry("content", text.substring(startIndex, endIndex).replace(startContent, "")),
                Map.entry("endIndex", endIndex)
        ));
    }
    private  Map<String, Object> postResetParagraph(Map<String, Object> paragraph) {
        Map<String, Object> result = filterTitleSpecialCharacters(paragraph);
        result = subTitle((Map<String, Object>) result);
        result = contentIsNull((Map<String, Object>) result);
        return result;
    }


    private  List<Map<String, Object>> parseToTree(String text, int index) {
        if (index >= contentLevelPattern.size()) return new ArrayList<>();

        List<Map<String, Object>> levelContentList = parseTitleLevel(text,contentLevelPattern , index);
        int cursor = 0;
        for (int i = 0; i < levelContentList.size(); i++) {
            Map<String, Object> blockData = getLevelBlock(text, levelContentList, i, cursor);
            cursor = (Integer) blockData.get("endIndex");

            List<Map<String, Object>> children = parseToTree((String) blockData.get("content"), index + 1);
            if (!children.isEmpty()) {
                levelContentList.get(i).put("children", children);
            } else {
                levelContentList.get(i).put("children", postHandlerParagraph((String) blockData.get("content"), withFilter, limit));
            }
        }

        if (!levelContentList.isEmpty()) {

            int endIndex = text.indexOf((String) levelContentList.get(0).get("content"));
            if (endIndex == 0) return levelContentList;

            String otherContent = text.substring(0, endIndex);
            List<Map<String, Object>> children = parseToTree(otherContent, index);
            if (!children.isEmpty()) {
                levelContentList.addAll(0, children);
            } else if (!otherContent.trim().isEmpty()) {
                for (String row : postHandlerParagraph(otherContent, withFilter, limit)) {
                    levelContentList.add(toTreeObj(row, "block"));
                }

            }
        } else if (text.trim().length() > 0) {
            for (String row : postHandlerParagraph(text, withFilter, limit)) {
                levelContentList.add(toTreeObj(row, "block"));
            }
        }

        return levelContentList;
    }

    public  List<String> reFindAll(String regex, String input) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        List<String> matches = new ArrayList<>();

        while (matcher.find()) {
            matches.add(matcher.group());
        }

        return matches;
    }

    // 假设这是在SplitModel类中扩展的方法
    private  List<Map<String, Object>> parseLevel(String text, String pattern) {
        List<Map<String, Object>> results = new ArrayList<>();
        Pattern compiledPattern = Pattern.compile(pattern);
        Matcher matcher = compiledPattern.matcher(text);

        int lastIndex = 0;
        while (matcher.find()) {
            Map<String, Object> result = new HashMap<>();
            result.put("title", matcher.group());
            result.put("content", text.substring(lastIndex, matcher.start()).trim());
            results.add(result);
            lastIndex = matcher.end();
        }
        // 添加最后一段内容，如果没有匹配到模式，则整个文本作为最后一段的内容
        if (lastIndex < text.length()) {
            Map<String, Object> lastResult = new HashMap<>();
            lastResult.put("content", text.substring(lastIndex).trim());
            results.add(lastResult);
        }

        return results;
    }



    private String filterSpecialChar(String content, boolean withFilter) {
        if (withFilter) {
            content = content.replaceAll("\n+", "\n");
            content = content.replaceAll(" +", " ");
            content = content.replaceAll("#+", "");
            content = content.replaceAll("\t+", "");
        }
        return content;
    }

    // ... 其他类和方法
}
