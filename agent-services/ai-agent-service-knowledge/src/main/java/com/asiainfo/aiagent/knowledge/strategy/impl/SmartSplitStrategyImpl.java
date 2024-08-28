package com.asiainfo.aiagent.knowledge.strategy.impl;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.DocType;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.spliter.MdTreeSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;

@Service
public class SmartSplitStrategyImpl extends DocSplitCommon {

//    default_pattern_list = [re.compile('(?<=^)# .*|(?<=\\n)# .*'),
//            re.compile('(?<=\\n)(?<!#)## (?!#).*|(?<=^)(?<!#)## (?!#).*'),
//            re.compile("(?<=\\n)(?<!#)### (?!#).*|(?<=^)(?<!#)### (?!#).*"),
//            re.compile("(?<=\\n)(?<!#)#### (?!#).*|(?<=^)(?<!#)#### (?!#).*"),
//            re.compile("(?<=\\n)(?<!#)##### (?!#).*|(?<=^)(?<!#)##### (?!#).*"),
//            re.compile("(?<=\\n)(?<!#)###### (?!#).*|(?<=^)(?<!#)###### (?!#).*")]


    private static Set<String> SUPPORT_SUFFIX
            = Set.of(DocType.MD.getKey(),
            DocType.TXT.getKey(),
            DocType.DOC.getKey(),
            DocType.DOCX.getKey(),
            DocType.PDF.getKey());


    public SmartSplitStrategyImpl(ChatModel chatModel) {
        super(chatModel);
    }

    @Override
    public SplitType type() {
        return SplitType.SMART;
    }

    @Override
    protected StoreDocVo convertDocuments(List<Document> documents, String fileName) {
        StoreDocVo storeDocVo = new StoreDocVo();
        List<StoreDocSegVo> segVoList = documents.stream().map(doc -> {
            Map<String, Object> metadata = doc.getMetadata();

            StoreDocSegVo storeDocSegVo = new StoreDocSegVo();
            storeDocSegVo.setBlockId(doc.getId());
            storeDocSegVo.setContent(doc.getContent());
            storeDocSegVo.setCharCount((long) doc.getContent().length());
            String title = (String) metadata.get(METADATA_TITLE);
            storeDocSegVo.setTitle(title);
            storeDocSegVo.setSegTitleAsQuestion((Boolean) doc.getMetadata().get(METADATA_TITLE_AS_Q));
            storeDocSegVo.setDocType((String) doc.getMetadata().get(METADATA_TYPE));
            storeDocSegVo.setEnabled((Integer) doc.getMetadata().get(METADATA_ENABLE));
            return storeDocSegVo;
        }).collect(Collectors.toList());

        storeDocVo.setDocuments(segVoList);
        storeDocVo.setTitle(fileName);
        return storeDocVo;
    }

    @Override
    protected List<Document> getDocuments(MultipartFile file, SplitDto dto) {
        List<Document> documents = null;
        MdTreeSplitter treeSplitter = new MdTreeSplitter();
        if (DocType.MD.getKey().equals(FileUtil.getSuffix(file.getOriginalFilename()))) {
            TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
            documents = treeSplitter.split(reader.read());
        } else {
            File markDown = toMarkDown(file);

            TikaDocumentReader docReader = new TikaDocumentReader(new FileSystemResource(markDown));

            // 拆分文档
            documents = treeSplitter.split(docReader.read());
            // 清除临时文件
            removeTmpFile(markDown);
        }


        // 文档总结

        // todo 关键字提取

        return documents.stream().map(document -> {
            Map<String, Object> metadata = document.getMetadata();
            String title = getTitle(document.getContent());
            metadata.put(METADATA_TYPE, type().getDocType());
            metadata.put(METADATA_TITLE, title);
            metadata.put(METADATA_TITLE_AS_Q, dto.getSegTitleAsQuestion());
            metadata.put(METADATA_CONTENT, document.getContent());
            return document;
//            return new Document(title, metadata);
        }).collect(Collectors.toList());
    }

    @Override
    public Boolean isSupport(MultipartFile file) {
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        if (StringUtils.isEmpty(suffix)) {
            return false;
        }
        return SUPPORT_SUFFIX.contains(suffix);
    }

    public String getTitle(String content) {
        for (String s : content.split("\n")) {
            if (StringUtils.hasText(s)) {
                return s;
            }
        }
        return null;
    }
}
