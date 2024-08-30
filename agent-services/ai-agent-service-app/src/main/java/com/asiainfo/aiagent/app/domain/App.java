package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Map;

/**
 * 应用对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "app_app",autoResultMap = true)
public class App extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String descr;

    /**
     * logo地址
     */
    private String logo;

    /**
     * 应用类型
     */
    private Integer type;

    /**
     * 是否多轮对话，1：是：0否
     */
    private Integer multipleWheels;

    /**
     * 开场白
     */
    private String prologue;

    /**
     * 问题优化
     */
    private Integer questionOptimize;

    /**
     * 默认提示词模版
     */
    private String defaultPrompt;

    /**
     * 工作流版本
     */
    private String workflowVersion;

    /**
     * 问题联系人
     */
    private String contact;


    @TableField(value = "model_setting",
            typeHandler = FastjsonTypeHandler.class)
    private ModelSetting modelSetting;

    @TableField(value = "knowledge_store_setting",
            typeHandler = FastjsonTypeHandler.class)
    private KnowledgeStoreSetting knowledgeStoreSetting;



    @Data
    public static class ModelSetting{

        private Float temperature = 0.3f;

        private Integer topK;

        private Integer topP;

        private Integer maxAnswerLength;

    }

    @Data
    public static class KnowledgeStoreSetting{

        /**
         * embedding：向量检索
         */

        private String searchMode = "embedding";


        private Integer topN = 3;

        private Double similarity = 0.5;


        private Integer maxParagraphCharNumber = 3000;


        private NoReferencesSetting noReferencesSetting;
    }

    @Data
    public static class NoReferencesSetting{

        /**
         * designated_answer: 指定回复
         * ai_questioning：继续向ai提问
         */
        private String status;

        private String value;

    }

}
