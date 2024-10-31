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
import com.agents.builder.main.domain.vo.SystemSettingVo;
import com.agents.builder.main.domain.bo.SystemSettingBo;
import com.agents.builder.main.service.ISystemSettingService;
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
@RequestMapping("/main/setting")
public class SystemSettingController extends BaseController {

    private final ISystemSettingService systemSettingService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:setting:list")
    @GetMapping("/list")
    public TableDataInfo<SystemSettingVo> list(SystemSettingBo bo, PageQuery pageQuery) {
        return systemSettingService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:setting:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(SystemSettingBo bo, HttpServletResponse response) {
        List<SystemSettingVo> list = systemSettingService.queryList(bo);
        ExcelUtil.exportExcel(list, "", SystemSettingVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:setting:query")
    @GetMapping("/{createTime}")
    public R<SystemSettingVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(systemSettingService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:setting:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody SystemSettingBo bo) {
        return toAjax(systemSettingService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:setting:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody SystemSettingBo bo) {
        return toAjax(systemSettingService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:setting:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(systemSettingService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
