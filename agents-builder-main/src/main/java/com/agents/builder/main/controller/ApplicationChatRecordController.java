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
import com.agents.builder.main.domain.vo.ApplicationChatRecordVo;
import com.agents.builder.main.domain.bo.ApplicationChatRecordBo;
import com.agents.builder.main.service.IApplicationChatRecordService;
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
@RequestMapping("/main/chatRecord")
public class ApplicationChatRecordController extends BaseController {

    private final IApplicationChatRecordService applicationChatRecordService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:chatRecord:list")
    @GetMapping("/list")
    public TableDataInfo<ApplicationChatRecordVo> list(ApplicationChatRecordBo bo, PageQuery pageQuery) {
        return applicationChatRecordService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:chatRecord:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ApplicationChatRecordBo bo, HttpServletResponse response) {
        List<ApplicationChatRecordVo> list = applicationChatRecordService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ApplicationChatRecordVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:chatRecord:query")
    @GetMapping("/{createTime}")
    public R<ApplicationChatRecordVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(applicationChatRecordService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:chatRecord:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationChatRecordBo bo) {
        return toAjax(applicationChatRecordService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:chatRecord:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationChatRecordBo bo) {
        return toAjax(applicationChatRecordService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:chatRecord:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(applicationChatRecordService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
