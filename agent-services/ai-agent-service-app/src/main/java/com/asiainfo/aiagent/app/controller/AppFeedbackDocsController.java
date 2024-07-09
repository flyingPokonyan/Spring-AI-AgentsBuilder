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
import com.asiainfo.aiagent.app.domain.vo.AppFeedbackDocsVo;
import com.asiainfo.aiagent.app.domain.bo.AppFeedbackDocsBo;
import com.asiainfo.aiagent.app.service.IAppFeedbackDocsService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 反馈关联文档
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/feedbackDocs")
public class AppFeedbackDocsController extends BaseController {

    private final IAppFeedbackDocsService appFeedbackDocsService;

    /**
     * 查询反馈关联文档列表
     */
    @SaCheckPermission("app:feedbackDocs:list")
    @GetMapping("/list")
    public TableDataInfo<AppFeedbackDocsVo> list(AppFeedbackDocsBo bo, PageQuery pageQuery) {
        return appFeedbackDocsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出反馈关联文档列表
     */
    @SaCheckPermission("app:feedbackDocs:export")
    @Log(title = "反馈关联文档", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppFeedbackDocsBo bo, HttpServletResponse response) {
        List<AppFeedbackDocsVo> list = appFeedbackDocsService.queryList(bo);
        ExcelUtil.exportExcel(list, "反馈关联文档", AppFeedbackDocsVo.class, response);
    }

    /**
     * 获取反馈关联文档详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:feedbackDocs:query")
    @GetMapping("/{id}")
    public R<AppFeedbackDocsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(appFeedbackDocsService.queryById(id));
    }

    /**
     * 新增反馈关联文档
     */
    @SaCheckPermission("app:feedbackDocs:add")
    @Log(title = "反馈关联文档", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AppFeedbackDocsBo bo) {
        return toAjax(appFeedbackDocsService.insertByBo(bo));
    }

    /**
     * 修改反馈关联文档
     */
    @SaCheckPermission("app:feedbackDocs:edit")
    @Log(title = "反馈关联文档", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AppFeedbackDocsBo bo) {
        return toAjax(appFeedbackDocsService.updateByBo(bo));
    }

    /**
     * 删除反馈关联文档
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:feedbackDocs:remove")
    @Log(title = "反馈关联文档", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(appFeedbackDocsService.deleteWithValidByIds(List.of(ids), true));
    }
}
