package com.asiainfo.aiagent.knowledge.strategy.common;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.DocType;
import com.asiainfo.aiagent.knowledge.strategy.DocSplitStrategy;
import com.asiainfo.aiagent.knowledge.utils.AsposeUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.SummaryMetadataEnricher;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;
import static com.asiainfo.aiagent.knowledge.strategy.impl.SmartSplitStrategyImpl.SUMMARY_PROMPT;

@RequiredArgsConstructor
@Slf4j
public abstract class DocSplitCommon implements DocSplitStrategy {

    public static final String SECTION_SUMMARY_METADATA_KEY = "section_summary";

    public static final String SUMMARY_PROMPT = """
            你是一个段落总结专家，你拥有强大的文档片段总结能力，你擅长中文、英文的文档片段总结，
            现在你需要按照要求根据下面提供的文档片段内容总结出一个合理的标题。
            要求：
            - 总结出的标题语义必须符合原段落
            - 总结出的标题不要过长，控制在50字以内
            - 你只需要回答总结后的标题即可，不需要解释、不需要出现标题内容以外的字样
            - 总结出的标题必须是中文
            文档片段：
            ---
            {context_str}
            ---
            """;


    protected final ChatModel chatModel;


    public static final Integer DEFAULT_MAX_SEG_LENGTH = 2000;


    @Override
    public List<StoreDocVo> split(SplitDto dto) {

        log.info("开始文档：{}",type().getName());

        return dto.getFile().stream().map(file -> {

            Assert.isTrue(isSupport(file), "不支持的文件类型");

            // 拆分文档
            List<Document> documents = getDocuments(file,dto);

            setBaseMetaData(file.getName(), documents);

            // 转换文档
            return convertDocuments(documents, file.getOriginalFilename());
        }).collect(Collectors.toList());

    }

    public String getDefaultTitle(String content) {
        for (String s : content.split("\n")) {
            if (StringUtils.hasText(s)){
                return s;
            }
        }
        return null;
    }

    protected void removeTmpFile(File markDown) {
        String path = markDown.getAbsoluteFile().getParent();
        for (File file : FileUtil.ls(path)) {
            boolean del = FileUtil.del(file);
            if (!del){
                log.error("临时文件：{}删除失败", file.getAbsolutePath());
            }
        }
        FileUtil.del(path);
    }

    @SneakyThrows
    protected File toMarkDown(MultipartFile file) {
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());

        return switch (DocType.getByKey(suffix)) {
            case DOC, DOCX -> AsposeUtil.docx2Md(file.getInputStream());
            case PDF -> AsposeUtil.pdf2Md(file.getInputStream());
            default -> throw new IllegalArgumentException("不支持的文件类型");
        };

    }

    protected abstract StoreDocVo convertDocuments(List<Document> documents, String fileName);

    protected void setBaseMetaData(String docFileName, List<Document> documents) {
        documents.forEach(document -> {
            Map<String, Object> metadata = document.getMetadata();

            metadata.put(METADATA_DOC_NAME, docFileName);
            metadata.put(METADATA_TIME, new Date());
            metadata.put(METADATA_ENABLE, EnableStatus.ENABLE.getCode());
            // todo 用户id

        });
    }


    protected List<Document> smartSummaryTitle(List<Document> documents){
        log.info("========》开始智能生成标题");

        SummaryMetadataEnricher enricher = new SummaryMetadataEnricher(chatModel,List.of(SummaryMetadataEnricher.SummaryType.CURRENT), SUMMARY_PROMPT, MetadataMode.ALL);

        return enricher.apply(documents);
    }


    protected abstract Boolean isSupport(MultipartFile file);


    protected abstract List<Document> getDocuments(MultipartFile file,SplitDto dto);


}
