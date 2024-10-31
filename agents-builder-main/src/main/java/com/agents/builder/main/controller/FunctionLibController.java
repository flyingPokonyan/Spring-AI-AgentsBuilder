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
import com.agents.builder.main.domain.vo.FunctionLibVo;
import com.agents.builder.main.domain.bo.FunctionLibBo;
import com.agents.builder.main.service.IFunctionLibService;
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
@RequestMapping("/main/lib")
public class FunctionLibController extends BaseController {

    private final IFunctionLibService functionLibService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:lib:list")
    @GetMapping("/list")
    public TableDataInfo<FunctionLibVo> list(FunctionLibBo bo, PageQuery pageQuery) {
        return functionLibService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:lib:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FunctionLibBo bo, HttpServletResponse response) {
        List<FunctionLibVo> list = functionLibService.queryList(bo);
        ExcelUtil.exportExcel(list, "", FunctionLibVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:lib:query")
    @GetMapping("/{createTime}")
    public R<FunctionLibVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(functionLibService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:lib:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FunctionLibBo bo) {
        return toAjax(functionLibService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:lib:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FunctionLibBo bo) {
        return toAjax(functionLibService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:lib:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(functionLibService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
