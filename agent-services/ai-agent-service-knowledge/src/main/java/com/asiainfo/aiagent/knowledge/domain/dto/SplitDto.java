package com.asiainfo.aiagent.knowledge.domain.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class SplitDto {

    @NotNull(message = "文档文件不能为空")
    private MultipartFile file;

    /**
     * smart: 智能分段
     * customize：自定义
     * default: 默认标准拆分
     */
    @NotBlank(message = "分段策略不能为空")
    private String splitStrategy;

    /**
     * 拆分关键字，splitType自定义时必传
     */
    private String splitKey;

    /**
     * 最大段大小，splitType自定义时必传
     */
    private Integer segLength;

    /**
     * 是否自动清洗
     */
    private boolean autoClean;

}
