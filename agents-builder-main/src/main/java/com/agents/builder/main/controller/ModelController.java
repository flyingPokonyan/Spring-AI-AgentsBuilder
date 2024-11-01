package com.agents.builder.main.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.agents.builder.common.web.annotation.RepeatSubmit;
import com.agents.builder.common.web.annotation.Log;
import com.agents.builder.common.web.core.BaseController;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.common.core.domain.R;
import com.agents.builder.common.core.validate.AddGroup;
import com.agents.builder.common.core.validate.EditGroup;
import com.agents.builder.common.web.enums.BusinessType;
import com.agents.builder.common.core.excel.utils.ExcelUtil;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.domain.bo.ModelBo;
import com.agents.builder.main.service.IModelService;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;

/**
 * 
 *
 * @author Angus
 * @date 2024-10-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/main/model")
public class ModelController extends BaseController {

    private final IModelService modelService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:model:list")
    @GetMapping("/list")
    public TableDataInfo<ModelVo> list(ModelBo bo, PageQuery pageQuery) {
        return modelService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:model:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ModelBo bo, HttpServletResponse response) {
        List<ModelVo> list = modelService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ModelVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param 主键
     */
    @SaCheckPermission("main:model:query")
    @GetMapping("/{id}")
    public R<ModelVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(modelService.queryById(id));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:model:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ModelBo bo) {
        return toAjax(modelService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:model:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ModelBo bo) {
        return toAjax(modelService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:model:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long ids) {
        return toAjax(modelService.deleteWithValidByIds(List.of(ids), true));
    }
}
