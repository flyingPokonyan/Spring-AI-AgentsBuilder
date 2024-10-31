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
import com.agents.builder.main.domain.vo.ApplicationVo;
import com.agents.builder.main.domain.bo.ApplicationBo;
import com.agents.builder.main.service.IApplicationService;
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
@RequestMapping("/main/application")
public class ApplicationController extends BaseController {

    private final IApplicationService applicationService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:application:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationVo> list(ApplicationBo bo, PageQuery pageQuery) {
        return applicationService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:application:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationBo bo, HttpServletResponse response) {
        List<ApplicationVo> list = applicationService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:application:query")
    @GetMapping("/{createTime}")
    public R<ApplicationVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:application:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationBo bo) {
        return toAjax(applicationService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:application:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationBo bo) {
        return toAjax(applicationService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:application:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
