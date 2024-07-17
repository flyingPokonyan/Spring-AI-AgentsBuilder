package com.asiainfo.aiagent.knowledge.spliter;

import com.asiainfo.aiagent.knowledge.utils.TextParser;
import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class MdTreeSplitter extends TextSplitter {
    static List<String> defaultPatternList = Arrays.asList(
            "(?<=^)# .*|(?<=\\n)# .*",
            "(?<=\\n)(?<!#)## (?!#).*|(?<=^)(?<!#)## (?!#).*",
            "(?<=\\n)(?<!#)### (?!#).*|(?<=^)(?<!#)### (?!#).*",
            "(?<=\\n)(?<!#)#### (?!#).*|(?<=^)(?<!#)#### (?!#).*",
            "(?<=\\n)(?<!#)##### (?!#).*|(?<=^)(?<!#)##### (?!#).*",
            "(?<=\\n)(?<!#)###### (?!#).*|(?<=^)(?<!#)###### (?!#).*"
    );

    @Override
    protected List<String> splitText(String text) {
        TextParser textParser = new TextParser(defaultPatternList,false, 1000);
        List<Map<String, Object>> parse =
                textParser.parse(text);

        return null;
    }
}
