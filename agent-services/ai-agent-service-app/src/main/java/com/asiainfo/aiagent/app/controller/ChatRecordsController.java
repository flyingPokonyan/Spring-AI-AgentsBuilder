package com.asiainfo.aiagent.app.controller;

import java.util.List;

import com.asiainfo.aiagent.app.domain.dto.ImportDocDto;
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
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsVo;
import com.asiainfo.aiagent.app.domain.bo.ChatRecordsBo;
import com.asiainfo.aiagent.app.service.IChatRecordsService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 对话记录
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/records")
public class ChatRecordsController extends BaseController {

    private final IChatRecordsService chatRecordsService;

    /**
     * 查询对话记录列表
     */
    @SaCheckPermission("app:records:list")
    @GetMapping("/list")
    public TableDataInfo<ChatRecordsVo> list(ChatRecordsBo bo, PageQuery pageQuery) {
        return chatRecordsService.queryPageList(bo, pageQuery);
    }




    /**
     * 导出对话记录列表
     */
    @SaCheckPermission("app:records:export")
    @Log(title = "对话记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ChatRecordsBo bo, HttpServletResponse response) {
        List<ChatRecordsVo> list = chatRecordsService.queryList(bo);
        ExcelUtil.exportExcel(list, "对话记录", ChatRecordsVo.class, response);
    }

    /**
     * 获取对话记录详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:records:query")
    @GetMapping("/{id}")
    public R<ChatRecordsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(chatRecordsService.queryById(id));
    }

    /**
     * 新增对话记录
     */
    @SaCheckPermission("app:records:add")
    @Log(title = "对话记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ChatRecordsBo bo) {
        return toAjax(chatRecordsService.insertByBo(bo));
    }

    /**
     * 修改对话记录
     */
    @SaCheckPermission("app:records:edit")
    @Log(title = "对话记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ChatRecordsBo bo) {
        return toAjax(chatRecordsService.updateByBo(bo));
    }

    /**
     * 导入对话到文档
     */
    @SaCheckPermission("app:records:edit")
    @Log(title = "对话记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/importDoc")
    public R<ChatRecordsVo> importDoc(@Validated(AddGroup.class) @RequestBody ImportDocDto dto) {
        return R.ok(chatRecordsService.importDoc(dto));
    }

    /**
     * 删除对话记录
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:records:remove")
    @Log(title = "对话记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(chatRecordsService.deleteWithValidByIds(List.of(ids), true));
    }
}
