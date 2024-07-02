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
import com.asiainfo.aiagent.app.domain.vo.QuestionCategoryVo;
import com.asiainfo.aiagent.app.domain.bo.QuestionCategoryBo;
import com.asiainfo.aiagent.app.service.IQuestionCategoryService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 问题类型
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/questionCategory")
public class QuestionCategoryController extends BaseController {

    private final IQuestionCategoryService questionCategoryService;

    /**
     * 查询问题类型列表
     */
    @SaCheckPermission("app:questionCategory:list")
    @GetMapping("/list")
    public TableDataInfo<QuestionCategoryVo> list(QuestionCategoryBo bo, PageQuery pageQuery) {
        return questionCategoryService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出问题类型列表
     */
    @SaCheckPermission("app:questionCategory:export")
    @Log(title = "问题类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(QuestionCategoryBo bo, HttpServletResponse response) {
        List<QuestionCategoryVo> list = questionCategoryService.queryList(bo);
        ExcelUtil.exportExcel(list, "问题类型", QuestionCategoryVo.class, response);
    }

    /**
     * 获取问题类型详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:questionCategory:query")
    @GetMapping("/{id}")
    public R<QuestionCategoryVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(questionCategoryService.queryById(id));
    }

    /**
     * 新增问题类型
     */
    @SaCheckPermission("app:questionCategory:add")
    @Log(title = "问题类型", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody QuestionCategoryBo bo) {
        return toAjax(questionCategoryService.insertByBo(bo));
    }

    /**
     * 修改问题类型
     */
    @SaCheckPermission("app:questionCategory:edit")
    @Log(title = "问题类型", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody QuestionCategoryBo bo) {
        return toAjax(questionCategoryService.updateByBo(bo));
    }

    /**
     * 删除问题类型
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:questionCategory:remove")
    @Log(title = "问题类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(questionCategoryService.deleteWithValidByIds(List.of(ids), true));
    }
}
