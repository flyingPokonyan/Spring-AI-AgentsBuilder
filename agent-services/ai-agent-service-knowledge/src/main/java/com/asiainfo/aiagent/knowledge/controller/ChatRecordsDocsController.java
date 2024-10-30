package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;

import com.asiainfo.aiagent.knowledge.domain.bo.ChatRecordsDocsBo;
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
import com.asiainfo.aiagent.knowledge.domain.vo.ChatRecordsDocsVo;
import com.asiainfo.aiagent.knowledge.service.IAppChatRecordsDocsService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 对话记录关联文档
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/chatRecordsDocs")
public class ChatRecordsDocsController extends BaseController {

    private final IAppChatRecordsDocsService appFeedbackDocsService;

    /**
     * 查询对话记录关联文档列表
     */
    @SaCheckPermission("app:chatRecordsDocs:list")
    @GetMapping("/list")
    public TableDataInfo<ChatRecordsDocsVo> list(ChatRecordsDocsBo bo, PageQuery pageQuery) {
        return appFeedbackDocsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出对话记录关联文档列表
     */
    @SaCheckPermission("app:chatRecordsDocs:export")
    @Log(title = "对话记录关联文档", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ChatRecordsDocsBo bo, HttpServletResponse response) {
        List<ChatRecordsDocsVo> list = appFeedbackDocsService.queryList(bo);
        ExcelUtil.exportExcel(list, "对话记录关联文档", ChatRecordsDocsVo.class, response);
    }

    /**
     * 获取对话记录关联文档详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:chatRecordsDocs:query")
    @GetMapping("/{id}")
    public R<ChatRecordsDocsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(appFeedbackDocsService.queryById(id));
    }

    /**
     * 新增对话记录关联文档
     */
    @SaCheckPermission("app:chatRecordsDocs:add")
    @Log(title = "对话记录关联文档", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ChatRecordsDocsBo bo) {
        return toAjax(appFeedbackDocsService.insertByBo(bo));
    }

    /**
     * 修改对话记录关联文档
     */
    @SaCheckPermission("app:chatRecordsDocs:edit")
    @Log(title = "对话记录关联文档", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ChatRecordsDocsBo bo) {
        return toAjax(appFeedbackDocsService.updateByBo(bo));
    }

    /**
     * 删除对话记录关联文档
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:chatRecordsDocs:remove")
    @Log(title = "对话记录关联文档", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(appFeedbackDocsService.deleteWithValidByIds(List.of(ids), true));
    }
}
