package com.asiainfo.aiagent.app.util;

import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.stream.Collectors;

public class EmbedUtil {


    public static String doc2Text(List<Document> documents) {
        return DocUtil.distinct(documents).stream()
                .map(doc-> {
                    String type = (String) doc.getMetadata().get(DocMetaData.METADATA_TYPE);
                    if (SplitType.DEFAULT_QA.getDocType().equals(type)){
                        return doc.getContent();
                    }
                    return (String) doc.getMetadata().get(DocMetaData.METADATA_CONTENT);
                }).collect(Collectors.joining(System.lineSeparator()));
    }
}
