package com.asiainfo.aiagent.knowledge.strategy.common;

import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.strategy.DocSplitStrategy;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

public abstract class DocSplitCommon implements DocSplitStrategy {

    public static final String METADATA_NAME = "name";

    public static final String METADATA_TITLE = "title";

    public static final String METADATA_PARENT_DOC_ID = "docId";

    public static final String METADATA_DATA = "data";

    public static final Integer DEFAULT_MAX_SEG_LENGTH = 1000;


    @Override
    public List<StoreDocSegVo> split(SplitDto dto) {
        MultipartFile file = dto.getFile();

        TextReader textReader = new TextReader(file.getResource());
        textReader.getCustomMetadata().put(METADATA_NAME,file.getName());

        List<Document> documents = getDocuments(textReader);

        documents.forEach(document -> {
            document.getMetadata().put(METADATA_TITLE,getTitle(document.getContent()));
        });

        return DocUtil.documents2StoreDocSegVo(documents);
    }

    private String getTitle(String content) {
        for (String s : content.split("\n")) {
            if (StringUtils.hasText(s)){
                return s;
            }
        }
        return null;
    }



    protected abstract List<Document> getDocuments(TextReader textReader);


}
