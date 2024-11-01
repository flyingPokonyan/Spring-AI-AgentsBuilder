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
import com.agents.builder.main.domain.vo.ProblemVo;
import com.agents.builder.main.domain.bo.ProblemBo;
import com.agents.builder.main.service.IProblemService;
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
@RequestMapping("/main/problem")
public class ProblemController extends BaseController {

    private final IProblemService problemService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:problem:list")
    @GetMapping("/list")
    public TableDataInfo<ProblemVo> list(ProblemBo bo, PageQuery pageQuery) {
        return problemService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:problem:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ProblemBo bo, HttpServletResponse response) {
        List<ProblemVo> list = problemService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ProblemVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param 主键
     */
    @SaCheckPermission("main:problem:query")
    @GetMapping("/{id}")
    public R<ProblemVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(problemService.queryById(id));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:problem:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ProblemBo bo) {
        return toAjax(problemService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:problem:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ProblemBo bo) {
        return toAjax(problemService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:problem:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long ids) {
        return toAjax(problemService.deleteWithValidByIds(List.of(ids), true));
    }
}
