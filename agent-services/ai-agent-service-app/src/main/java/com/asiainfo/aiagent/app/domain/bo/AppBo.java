package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 应用业务对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = App.class, reverseConvertGenerate = false)
public class AppBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 名称
     */
    @NotBlank(message = "名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;

    /**
     * 是否多轮对话，1：是：0否
     */
    @NotNull(message = "是否多轮对话，1：是：0否不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer multipleWheels;

    /**
     * 开场白
     */
    @NotBlank(message = "开场白不能为空", groups = { AddGroup.class, EditGroup.class })
    private String prologue;

    /**
     * 问题优化，1：开启，0：关闭
     */
    @NotNull(message = "问题优化，1：开启，0：关闭不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer questionOptimize;

    /**
     * 参数设置id
     */
    @NotNull(message = "参数设置id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long paramId;

    /**
     * 应用类型
     */
    @NotNull(message = "应用类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long categoryId;


}
