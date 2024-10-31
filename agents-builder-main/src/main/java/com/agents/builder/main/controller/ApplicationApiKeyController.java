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
import com.agents.builder.main.domain.vo.ApplicationApiKeyVo;
import com.agents.builder.main.domain.bo.ApplicationApiKeyBo;
import com.agents.builder.main.service.IApplicationApiKeyService;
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
@RequestMapping("/main/apiKey")
public class ApplicationApiKeyController extends BaseController {

    private final IApplicationApiKeyService applicationApiKeyService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:apiKey:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationApiKeyVo> list(ApplicationApiKeyBo bo, PageQuery pageQuery) {
        return applicationApiKeyService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:apiKey:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationApiKeyBo bo, HttpServletResponse response) {
        List<ApplicationApiKeyVo> list = applicationApiKeyService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationApiKeyVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:apiKey:query")
    @GetMapping("/{createTime}")
    public R<ApplicationApiKeyVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationApiKeyService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:apiKey:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationApiKeyBo bo) {
        return toAjax(applicationApiKeyService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:apiKey:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationApiKeyBo bo) {
        return toAjax(applicationApiKeyService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:apiKey:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationApiKeyService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
