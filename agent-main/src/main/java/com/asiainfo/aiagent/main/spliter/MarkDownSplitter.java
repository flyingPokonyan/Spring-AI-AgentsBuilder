package com.asiainfo.aiagent.main.spliter;

import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MarkDownSplitter extends TextSplitter {


    public static final String DEFAULT_SPLIT_KEY = "---";

    @Override
    protected List<String> splitText(String text) {
        return Arrays.stream(text.split(DEFAULT_SPLIT_KEY))
                .map(item-> DEFAULT_SPLIT_KEY + item)
                .collect(Collectors.toList());
    }
}

