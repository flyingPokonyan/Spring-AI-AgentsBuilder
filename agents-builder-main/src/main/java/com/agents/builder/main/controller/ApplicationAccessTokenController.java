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
import com.agents.builder.main.domain.vo.ApplicationAccessTokenVo;
import com.agents.builder.main.domain.bo.ApplicationAccessTokenBo;
import com.agents.builder.main.service.IApplicationAccessTokenService;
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
@RequestMapping("/main/accessToken")
public class ApplicationAccessTokenController extends BaseController {

    private final IApplicationAccessTokenService applicationAccessTokenService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:accessToken:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationAccessTokenVo> list(ApplicationAccessTokenBo bo, PageQuery pageQuery) {
        return applicationAccessTokenService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:accessToken:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationAccessTokenBo bo, HttpServletResponse response) {
        List<ApplicationAccessTokenVo> list = applicationAccessTokenService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationAccessTokenVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:accessToken:query")
    @GetMapping("/{createTime}")
    public R<ApplicationAccessTokenVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationAccessTokenService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:accessToken:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationAccessTokenBo bo) {
        return toAjax(applicationAccessTokenService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:accessToken:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationAccessTokenBo bo) {
        return toAjax(applicationAccessTokenService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:accessToken:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationAccessTokenService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
