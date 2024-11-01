package com.agents.builder.main.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.agents.builder.common.web.annotation.RepeatSubmit;
import com.agents.builder.common.web.annotation.Log;
import com.agents.builder.common.web.core.BaseController;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.common.core.domain.R;
import com.agents.builder.common.core.validate.AddGroup;
import com.agents.builder.common.core.validate.EditGroup;
import com.agents.builder.common.web.enums.BusinessType;
import com.agents.builder.common.core.excel.utils.ExcelUtil;
import com.agents.builder.main.domain.vo.ProblemParagraphMappingVo;
import com.agents.builder.main.domain.bo.ProblemParagraphMappingBo;
import com.agents.builder.main.service.IProblemParagraphMappingService;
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
@RequestMapping("/main/paragraphMapping")
public class ProblemParagraphMappingController extends BaseController {

    private final IProblemParagraphMappingService problemParagraphMappingService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:paragraphMapping:list")
    @GetMapping("/list")
    public TableDataInfo<ProblemParagraphMappingVo> list(ProblemParagraphMappingBo bo, PageQuery pageQuery) {
        return problemParagraphMappingService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:paragraphMapping:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ProblemParagraphMappingBo bo, HttpServletResponse response) {
        List<ProblemParagraphMappingVo> list = problemParagraphMappingService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ProblemParagraphMappingVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param 主键
     */
    @SaCheckPermission("main:paragraphMapping:query")
    @GetMapping("/{id}")
    public R<ProblemParagraphMappingVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(problemParagraphMappingService.queryById(id));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:paragraphMapping:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ProblemParagraphMappingBo bo) {
        return toAjax(problemParagraphMappingService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:paragraphMapping:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ProblemParagraphMappingBo bo) {
        return toAjax(problemParagraphMappingService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:paragraphMapping:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long ids) {
        return toAjax(problemParagraphMappingService.deleteWithValidByIds(List.of(ids), true));
    }
}
