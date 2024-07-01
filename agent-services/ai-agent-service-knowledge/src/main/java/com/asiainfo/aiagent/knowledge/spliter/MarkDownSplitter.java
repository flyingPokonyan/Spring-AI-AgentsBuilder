package com.asiainfo.aiagent.knowledge.spliter;

import com.asiainfo.aiagent.common.core.exception.ServiceException;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon.DEFAULT_MAX_SEG_LENGTH;

@Component
public class MarkDownSplitter extends TextSplitter {


    public static final String DEFAULT_SPLIT_KEY = "---";

    @Override
    protected List<String> splitText(String text) {
        text.replace("\n\n","\n");

        text.replace("\r\n","\n");

        validFormat(text);
        return Arrays.stream(text.split(DEFAULT_SPLIT_KEY))
                .collect(Collectors.toList());
    }

    private void validFormat(String doc) {
        String[] segList = doc.split(DEFAULT_SPLIT_KEY);
        if (segList.length < 2 && doc.length() > DEFAULT_MAX_SEG_LENGTH) {
            throw new ServiceException("markdown 格式不符合约定规范");
        }
        for (String seg : segList) {
            if (seg.length() > DEFAULT_MAX_SEG_LENGTH) {
                throw new ServiceException("markdown 格式不符合约定规范");
            }
        }

    }


}

