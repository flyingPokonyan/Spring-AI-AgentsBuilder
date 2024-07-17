package com.asiainfo.aiagent.knowledge.spliter;

import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;


public class CustomizeSplitter extends TokenTextSplitter {

    public static final Integer DEFAULT_SEG_LENGTH = 500;

    public static final Integer MIN_SEG_LENGTH = 350;

    public static final Integer MAX_SEG_LENGTH = 2048;

    public static final Integer MIN_EMBED_LENGTH = 30;


    private final String splitKey;

    private final Integer segLength;

    private final boolean autoClean;


    public CustomizeSplitter(String splitKey, Integer segLength, boolean autoClean) {
        super(segLength, MIN_SEG_LENGTH, MIN_EMBED_LENGTH, Math.min(2 * segLength, MAX_SEG_LENGTH), true);
        this.splitKey = splitKey;
        this.segLength = segLength;
        this.autoClean = autoClean;
    }

    public CustomizeSplitter() {
        this("", DEFAULT_SEG_LENGTH, false);
    }


    @Override
    protected List<String> splitText(String text) {
        if (StringUtils.hasText(splitKey)) {
            return splitByKey(text);
        }
        return super.splitText(text);
    }

    private List<String> splitByKey(String text) {
        List<String> segments = new ArrayList<>();
        String[] blocks = text.split(splitKey);
        for (String block : blocks) {
            if (block.length() < MIN_EMBED_LENGTH) {
                continue;
            }
            if (block.length() > MAX_SEG_LENGTH) {
                segments.addAll(super.splitText(block));
            } else {
                segments.add(block);
            }
        }
        return segments;
    }
}
