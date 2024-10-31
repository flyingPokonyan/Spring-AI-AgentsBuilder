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
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.domain.bo.ParagraphBo;
import com.agents.builder.main.service.IParagraphService;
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
@RequestMapping("/main/paragraph")
public class ParagraphController extends BaseController {

    private final IParagraphService paragraphService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:paragraph:list")
    @GetMapping("/list")
    public TableDataInfo<ParagraphVo> list(ParagraphBo bo, PageQuery pageQuery) {
        return paragraphService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:paragraph:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ParagraphBo bo, HttpServletResponse response) {
        List<ParagraphVo> list = paragraphService.queryList(bo);
        ExcelUtil.exportExcel(list, "", ParagraphVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:paragraph:query")
    @GetMapping("/{createTime}")
    public R<ParagraphVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(paragraphService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:paragraph:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ParagraphBo bo) {
        return toAjax(paragraphService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:paragraph:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ParagraphBo bo) {
        return toAjax(paragraphService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:paragraph:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(paragraphService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
