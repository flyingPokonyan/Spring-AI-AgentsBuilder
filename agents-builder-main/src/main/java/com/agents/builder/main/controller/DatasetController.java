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
import com.agents.builder.main.domain.vo.DatasetVo;
import com.agents.builder.main.domain.bo.DatasetBo;
import com.agents.builder.main.service.IDatasetService;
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
@RequestMapping("/main/dataset")
public class DatasetController extends BaseController {

    private final IDatasetService datasetService;

    /**
     * 查询列表
     */
    @SaCheckPermission("main:dataset:list")
    @GetMapping("/list")
    public TableDataInfo<DatasetVo> list(DatasetBo bo, PageQuery pageQuery) {
        return datasetService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出列表
     */
    @SaCheckPermission("main:dataset:export")
    @Log(title = "", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(DatasetBo bo, HttpServletResponse response) {
        List<DatasetVo> list = datasetService.queryList(bo);
        ExcelUtil.exportExcel(list, "", DatasetVo.class, response);
    }

    /**
     * 获取详细信息
     *
     * @param createTime 主键
     */
    @SaCheckPermission("main:dataset:query")
    @GetMapping("/{createTime}")
    public R<DatasetVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Date createTime) {
        return R.ok(datasetService.queryById(createTime));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:dataset:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody DatasetBo bo) {
        return toAjax(datasetService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:dataset:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody DatasetBo bo) {
        return toAjax(datasetService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:dataset:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{createTimes}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Date[] createTimes) {
        return toAjax(datasetService.deleteWithValidByIds(List.of(createTimes), true));
    }
}
