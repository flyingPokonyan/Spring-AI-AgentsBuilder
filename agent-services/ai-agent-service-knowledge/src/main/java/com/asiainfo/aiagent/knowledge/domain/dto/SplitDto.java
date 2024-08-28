package com.asiainfo.aiagent.knowledge.domain.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitDto {

    @NotNull(message = "文档文件不能为空")
    private List<MultipartFile> file;

    /**
     * smart: 智能分段
     * customize：自定义
     * qa: 问答对
     */
    private String splitStrategy;

    /**
     * 拆分关键字，splitType自定义时必传
     */
    private List<String> splitKey;

    /**
     * 最大段大小，splitType自定义时必传
     */
    private Integer segLength;

    /**
     * 设置分段标题为关联问题
     */
    private Boolean segTitleAsQuestion = false;

    /**
     * 是否自动清洗
     */
    private boolean autoClean;

    /**
     * 是否自动生成标题
     */
    private boolean generateTitle;

}
