package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.ChatRecordsDocs;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;


/**
 * 反馈关联文档视图对象 app_feedback_docs
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ChatRecordsDocs.class)
public class ChatRecordsDocsVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 文档段落id
     */
    @ExcelProperty(value = "文档段落id")
    private Long segId;

    /**
     * 知识库id
     */
    @ExcelProperty(value = "知识库id")
    private Long knowledgeId;

    /**
     * 文档id
     */
    @ExcelProperty(value = "文档id")
    private Long docId;

    /**
     * 对话
     */
    private Long chatId;

    /**
     * 相似度
     */
    private Double similarity;

    private StoreDocSegVo hitDoc;

    private StoreKnowledgeVo hitKnowledge;

}
