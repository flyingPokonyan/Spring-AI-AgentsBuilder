package com.asiainfo.aiagent.knowledge.strategy.impl;

import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.spliter.DefaultSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultSplitStrategyImpl extends DocSplitCommon {


    @Override
    protected List<Document> getDocuments(TextReader textReader) {
        List<Document> documents = textReader.get();
        DefaultSplitter splitter = new DefaultSplitter();
        return splitter.apply(documents);
    }



    @Override
    public SplitType type() {
        return SplitType.DEFAULT;
    }


}
