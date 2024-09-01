package com.asiainfo.aiagent.app.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.asiainfo.aiagent.common.web.annotation.RepeatSubmit;
import com.asiainfo.aiagent.common.web.annotation.Log;
import com.asiainfo.aiagent.common.web.core.BaseController;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.core.domain.R;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.common.core.excel.utils.ExcelUtil;
import com.asiainfo.aiagent.app.domain.vo.WorkflowVo;
import com.asiainfo.aiagent.app.domain.bo.WorkflowBo;
import com.asiainfo.aiagent.app.service.IWorkflowService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 应用工作流
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/components/workflow")
public class WorkflowController extends BaseController {

    private final IWorkflowService workflowService;

    /**
     * 查询应用工作流列表
     */
    @SaCheckPermission("components:workflow:list")
    @GetMapping("/list")
    public TableDataInfo<WorkflowVo> list(WorkflowBo bo, PageQuery pageQuery) {
        return workflowService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出应用工作流列表
     */
    @SaCheckPermission("components:workflow:export")
    @Log(title = "应用工作流", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(WorkflowBo bo, HttpServletResponse response) {
        List<WorkflowVo> list = workflowService.queryList(bo);
        ExcelUtil.exportExcel(list, "应用工作流", WorkflowVo.class, response);
    }

    /**
     * 获取应用工作流详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("components:workflow:query")
    @GetMapping("/{id}")
    public R<WorkflowVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(workflowService.queryById(id));
    }

    /**
     * 新增应用工作流
     */
    @SaCheckPermission("components:workflow:add")
    @Log(title = "应用工作流", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody WorkflowBo bo) {
        return toAjax(workflowService.insertByBo(bo));
    }

    /**
     * 修改应用工作流
     */
    @SaCheckPermission("components:workflow:edit")
    @Log(title = "应用工作流", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody WorkflowBo bo) {
        return toAjax(workflowService.updateByBo(bo));
    }

    /**
     * 删除应用工作流
     *
     * @param ids 主键串
     */
    @SaCheckPermission("components:workflow:remove")
    @Log(title = "应用工作流", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(workflowService.deleteWithValidByIds(List.of(ids), true));
    }
}
