package com.asiainfo.aiagent.knowledge;

import cn.hutool.core.io.FileUtil;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class TitleNode {
    String title;
    List<TitleNode> children;
    String content;

    TitleNode(String title, String content) {
        this.title = title;
        this.content = content;
        this.children = new ArrayList<>();
    }

    void addChild(TitleNode child) {
        children.add(child);
    }
}

public class MarkdownSplitter {

    private static final String HEADER_PATTERN = "(#{1,6})\\s*(.*)";

    public static void main(String[] args) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("D:\\文档\\笔记文档\\Java面试宝典\\Java体系知识点（JVM篇）.md"));
            TitleNode root = parseMarkdown(lines);
            writeMarkdownFiles(root,"split");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static TitleNode parseMarkdown(List<String> lines) {
        Stack<TitleNode> stack = new Stack<>();
        TitleNode current = null;

        for (String line : lines) {
            if (line.matches(HEADER_PATTERN)) {
                Matcher matcher = Pattern.compile(HEADER_PATTERN).matcher(line);
                if (matcher.find()) {
                    int level = matcher.group(1).length();
                    String title = matcher.group(2);
                    TitleNode newNode = new TitleNode(title, "");
                    if (stack.isEmpty() || stack.peek().children.size() == 0 || stack.peek().children.get(stack.peek().children.size() - 1).children.size() > 0) {
                        if (current != null) {
                            current.content += "\n";
                        }
                        current = newNode;
                        stack.push(current);
                    } else {
                        while (stack.size() > level) {
                            stack.pop();
                        }
                        current = stack.peek();
                        current.addChild(newNode);
                        stack.push(newNode);
                    }
                }
            } else if (current != null) {
                current.content += line + "\n";
            }
        }
        return stack.isEmpty() ? null : stack.pop();
    }

    private static void writeMarkdownFiles(TitleNode node, String prefix) throws IOException {
        if (node != null) {

            System.out.println(node.title);
            String newTitle = prefix.isEmpty() ? node.title : prefix + "_" + node.title;


            File file = new File( newTitle.replace(" ", "_") + ".md");

            if (!file.exists()){
                file = FileUtil.touch(newTitle.replace(" ", "_") + ".md");
            }
            Files.write(file.toPath(), node.content.getBytes());
            for (TitleNode child : node.children) {
                writeMarkdownFiles(child, newTitle);
            }
        }
    }
}
