package com.asiainfo.aiagent.knowledge.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SearchDto {

    /**
     * 查询文本
     */
    @NotBlank(message = "查询文本")
    private String queryText;

    /**
     * 相似度
     */
    @NotNull(message = "相似度")
    private Double similarity;

    /**
     * 返回分段数top
     */
    @NotNull(message = "返回分段数top")
    private Integer topN;

    /**
     * 检索方式
     */
    @NotBlank(message = "检索方式不能为空")
    private String searchMode;

    private Long appId;

    /**
     * 知识库id
     */
    private Long knowledgeId;


    private List<Long> knowledgeIds;




}
