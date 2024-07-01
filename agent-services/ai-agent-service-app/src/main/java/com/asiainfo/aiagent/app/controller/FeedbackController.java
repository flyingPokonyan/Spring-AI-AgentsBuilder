package com.asiainfo.aiagent.app.controller;

import java.util.List;

import com.asiainfo.aiagent.app.domain.dto.ResolveDto;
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
import com.asiainfo.aiagent.app.domain.vo.FeedbackVo;
import com.asiainfo.aiagent.app.domain.bo.FeedbackBo;
import com.asiainfo.aiagent.app.service.IFeedbackService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 反馈
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/feedback")
public class FeedbackController extends BaseController {

    private final IFeedbackService feedbackService;

    @PostMapping("/resolve")
//    @SaCheckPermission("app:feedback:edit")
    public R<Void> resolve(@RequestBody ResolveDto dto) {
        feedbackService.resolve(dto);
        return R.ok();
    }




    /**
     * 查询反馈列表
     */
    @SaCheckPermission("app:feedback:list")
    @GetMapping("/list")
    public TableDataInfo<FeedbackVo> list(FeedbackBo bo, PageQuery pageQuery) {
        return feedbackService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出反馈列表
     */
    @SaCheckPermission("app:feedback:export")
    @Log(title = "反馈", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FeedbackBo bo, HttpServletResponse response) {
        List<FeedbackVo> list = feedbackService.queryList(bo);
        ExcelUtil.exportExcel(list, "反馈", FeedbackVo.class, response);
    }

    /**
     * 获取反馈详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:feedback:query")
    @GetMapping("/{id}")
    public R<FeedbackVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(feedbackService.queryById(id));
    }

    /**
     * 新增反馈
     */
    @SaCheckPermission("app:feedback:add")
    @Log(title = "反馈", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FeedbackBo bo) {
        return toAjax(feedbackService.insertByBo(bo));
    }

    /**
     * 修改反馈
     */
    @SaCheckPermission("app:feedback:edit")
    @Log(title = "反馈", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FeedbackBo bo) {
        return toAjax(feedbackService.updateByBo(bo));
    }

    /**
     * 删除反馈
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:feedback:remove")
    @Log(title = "反馈", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(feedbackService.deleteWithValidByIds(List.of(ids), true));
    }
}
