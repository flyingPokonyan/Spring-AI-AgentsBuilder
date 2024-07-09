package com.asiainfo.aiagent.knowledge.strategy.common;

import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.strategy.DocSplitStrategy;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.METADATA_DOC_NAME;
import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.METADATA_TIME;

public abstract class DocSplitCommon implements DocSplitStrategy {



    public static final Integer DEFAULT_MAX_SEG_LENGTH = 2000;


    @Override
    public List<StoreDocVo> split(SplitDto dto) {

      return dto.getFile().stream().map(file->{

            TextReader textReader = new TextReader(file.getResource());

            textReader.getCustomMetadata().put(METADATA_DOC_NAME,file.getName());

            // 拆分文档
            List<Document> documents = getDocuments(textReader);

            // 转换文档
            return convertDocuments(documents,file.getOriginalFilename());
        }).collect(Collectors.toList());

    }

    protected abstract StoreDocVo convertDocuments(List<Document> documents,String fileName);

    protected void setBaseMetaData(String docFileName, List<Document> documents) {
        documents.forEach(document -> {
            Map<String, Object> metadata = document.getMetadata();

            metadata.put(METADATA_DOC_NAME, docFileName);
            metadata.put(METADATA_TIME,new Date());
            // todo 用户id

        });
    }





    protected abstract List<Document> getDocuments(TextReader textReader);


}
