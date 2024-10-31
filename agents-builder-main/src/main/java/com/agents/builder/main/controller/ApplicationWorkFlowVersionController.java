package com.agents.builder.main.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.agents.builder.common.idempotent.annotation.RepeatSubmit;
import com.agents.builder.common.log.annotation.Log;
import com.agents.builder.common.web.core.BaseController;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.common.core.domain.R;
import com.agents.builder.common.core.validate.AddGroup;
import com.agents.builder.common.core.validate.EditGroup;
import com.agents.builder.common.log.enums.BusinessType;
import com.agents.builder.common.excel.utils.ExcelUtil;
import com.agents.builder.main.domain.vo.ApplicationWorkFlowVersionVo;
import com.agents.builder.main.domain.bo.ApplicationWorkFlowVersionBo;
import com.agents.builder.main.service.IApplicationWorkFlowVersionService;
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
@RequestMapping("/main/workFlowVersion")
public class ApplicationWorkFlowVersionController extends BaseController {

    private final IApplicationWorkFlowVersionService applicationWorkFlowVersionService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:workFlowVersion:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationWorkFlowVersionVo> list(ApplicationWorkFlowVersionBo bo, PageQuery pageQuery) {
        return applicationWorkFlowVersionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:workFlowVersion:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationWorkFlowVersionBo bo, HttpServletResponse response) {
        List<ApplicationWorkFlowVersionVo> list = applicationWorkFlowVersionService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationWorkFlowVersionVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:workFlowVersion:query")
    @GetMapping("/{createTime}")
    public R<ApplicationWorkFlowVersionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationWorkFlowVersionService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:workFlowVersion:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationWorkFlowVersionBo bo) {
        return toAjax(applicationWorkFlowVersionService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:workFlowVersion:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationWorkFlowVersionBo bo) {
        return toAjax(applicationWorkFlowVersionService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:workFlowVersion:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationWorkFlowVersionService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
