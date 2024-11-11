package com.agents.builder.main.controller;

import java.util.List;

import com.agents.builder.common.core.constant.PermissionConstants;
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
@RequestMapping("/setting")
public class SystemSettingController extends BaseController {

    private final ISystemSettingService systemSettingService;

    /**
     * 查询列表
     */

    @GetMapping("/list")
    @SaCheckPermission(PermissionConstants.SETTING_READ)
    public TableDataInfo<SystemSettingVo> list(SystemSettingBo bo, PageQuery pageQuery) {
        return systemSettingService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */

    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(SystemSettingBo bo, HttpServletResponse response) {
        List<SystemSettingVo> list = systemSettingService.queryList(bo);
        ExcelUtil.exportExcel(list, "", SystemSettingVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param 主键
     */

    @GetMapping("/{id}")
    @SaCheckPermission(PermissionConstants.SETTING_READ)
    public R<SystemSettingVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(systemSettingService.queryById(id));
    }

    /**
     * 新增
     */

    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    @SaCheckPermission(PermissionConstants.SETTING_CREATE)
    public R<Void> add(@Validated(AddGroup.class) @RequestBody SystemSettingBo bo) {
        return toAjax(systemSettingService.insertByBo(bo));
    }

    /**
     * 修改
     */

    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    @SaCheckPermission(PermissionConstants.SETTING_UPDATE)
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody SystemSettingBo bo) {
        return toAjax(systemSettingService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */

    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    @SaCheckPermission(PermissionConstants.SETTING_DELETE)
    public R<Void> remove(@NotNull(message = "主键不能为空")
                          @PathVariable Long ids) {
        return toAjax(systemSettingService.deleteWithValidByIds(List.of(ids), true));
    }
}
