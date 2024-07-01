package com.asiainfo.aiagent.knowledge.strategy.impl;

import com.asiainfo.aiagent.common.core.enums.DocType;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.knowledge.spliter.MarkDownSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MdSplitStrategyImpl extends DocSplitCommon {


    @Override
    protected List<Document> getDocuments(TextReader textReader) {
        List<Document> documents = textReader.get();
        MarkDownSplitter splitter = new MarkDownSplitter();
        return splitter.apply(documents);
    }



    @Override
    public DocType type() {
        return DocType.MD;
    }


}
