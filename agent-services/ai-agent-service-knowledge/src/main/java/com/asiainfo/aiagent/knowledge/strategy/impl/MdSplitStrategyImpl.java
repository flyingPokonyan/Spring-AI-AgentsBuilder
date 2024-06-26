package com.asiainfo.aiagent.knowledge.strategy.impl;

import com.asiainfo.aiagent.common.core.enums.DocType;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.spliter.MarkDownSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import lombok.SneakyThrows;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class MdSplitStrategyImpl extends DocSplitCommon {



    @Override
    protected List<Document> getDocuments(TextReader textReader) {
        MarkDownSplitter splitter = new MarkDownSplitter();
        return splitter.apply(textReader.get());
    }

    @Override
    public DocType type() {
        return DocType.MD;
    }
}
