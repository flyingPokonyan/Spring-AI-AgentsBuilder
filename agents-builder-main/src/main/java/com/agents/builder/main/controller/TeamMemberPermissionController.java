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
import com.agents.builder.main.domain.vo.TeamMemberPermissionVo;
import com.agents.builder.main.domain.bo.TeamMemberPermissionBo;
import com.agents.builder.main.service.ITeamMemberPermissionService;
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
@RequestMapping("/main/memberPermission")
public class TeamMemberPermissionController extends BaseController {

    private final ITeamMemberPermissionService teamMemberPermissionService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:memberPermission:list")
    @GetMapping("/list")
    public TableDataInfo<TeamMemberPermissionVo> list(TeamMemberPermissionBo bo, PageQuery pageQuery) {
        return teamMemberPermissionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:memberPermission:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TeamMemberPermissionBo bo, HttpServletResponse response) {
        List<TeamMemberPermissionVo> list = teamMemberPermissionService.queryList(bo);
        ExcelUtil.exportExcel(list, "", TeamMemberPermissionVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("main:memberPermission:query")
    @GetMapping("/{id}")
    public R<TeamMemberPermissionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(teamMemberPermissionService.queryById(id));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:memberPermission:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody TeamMemberPermissionBo bo) {
        return toAjax(teamMemberPermissionService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:memberPermission:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody TeamMemberPermissionBo bo) {
        return toAjax(teamMemberPermissionService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param ids 主键串
     */
    @SaCheckPermission("main:memberPermission:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(teamMemberPermissionService.deleteWithValidByIds(List.of(ids), true));
    }
}
