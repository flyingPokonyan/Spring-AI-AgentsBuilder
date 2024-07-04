package com.asiainfo.aiagent.app.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.asiainfo.aiagent.common.idempotent.annotation.RepeatSubmit;
import com.asiainfo.aiagent.common.log.annotation.Log;
import com.asiainfo.aiagent.common.web.core.BaseController;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.core.domain.R;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.asiainfo.aiagent.common.log.enums.BusinessType;
import com.asiainfo.aiagent.common.excel.utils.ExcelUtil;
import com.asiainfo.aiagent.app.domain.vo.ChatSessionVo;
import com.asiainfo.aiagent.app.domain.bo.ChatSessionBo;
import com.asiainfo.aiagent.app.service.IChatSessionService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 会话
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/session")
public class ChatSessionController extends BaseController {

    private final IChatSessionService chatSessionService;

    /**
     * 查询会话列表
     */
    @SaCheckPermission("app:session:list")
    @GetMapping("/list")
    public TableDataInfo<ChatSessionVo> list(ChatSessionBo bo, PageQuery pageQuery) {
        return chatSessionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出会话列表
     */
    @SaCheckPermission("app:session:export")
    @Log(title = "会话", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ChatSessionBo bo, HttpServletResponse response) {
        List<ChatSessionVo> list = chatSessionService.queryList(bo);
        ExcelUtil.exportExcel(list, "会话", ChatSessionVo.class, response);
    }

    /**
     * 获取会话详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:session:query")
    @GetMapping("/{id}")
    public R<ChatSessionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(chatSessionService.queryById(id));
    }

    /**
     * 新增会话
     */
    @SaCheckPermission("app:session:add")
    @Log(title = "会话", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ChatSessionBo bo) {
        return toAjax(chatSessionService.insertByBo(bo));
    }

    /**
     * 修改会话
     */
    @SaCheckPermission("app:session:edit")
    @Log(title = "会话", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ChatSessionBo bo) {
        return toAjax(chatSessionService.updateByBo(bo));
    }

    /**
     * 删除会话
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:session:remove")
    @Log(title = "会话", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(chatSessionService.deleteWithValidByIds(List.of(ids), true));
    }
}
