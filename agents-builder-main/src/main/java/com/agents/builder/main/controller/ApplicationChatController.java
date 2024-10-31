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
import com.agents.builder.main.domain.vo.ApplicationChatVo;
import com.agents.builder.main.domain.bo.ApplicationChatBo;
import com.agents.builder.main.service.IApplicationChatService;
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
@RequestMapping("/main/chat")
public class ApplicationChatController extends BaseController {

    private final IApplicationChatService applicationChatService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:chat:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationChatVo> list(ApplicationChatBo bo, PageQuery pageQuery) {
        return applicationChatService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:chat:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationChatBo bo, HttpServletResponse response) {
        List<ApplicationChatVo> list = applicationChatService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationChatVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:chat:query")
    @GetMapping("/{createTime}")
    public R<ApplicationChatVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationChatService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:chat:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationChatBo bo) {
        return toAjax(applicationChatService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:chat:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationChatBo bo) {
        return toAjax(applicationChatService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:chat:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationChatService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
