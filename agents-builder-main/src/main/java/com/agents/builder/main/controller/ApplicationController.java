package com.agents.builder.main.controller;

import java.util.List;

import cn.hutool.core.lang.Assert;
import com.agents.builder.main.domain.bo.ApplicationAccessTokenBo;
import com.agents.builder.main.domain.bo.ApplicationDatasetMappingBo;
import com.agents.builder.main.domain.bo.DatasetBo;
import com.agents.builder.main.domain.dto.HitTestDto;
import com.agents.builder.main.domain.vo.ApplicationDatasetMappingVo;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.service.IApplicationDatasetMappingService;
import com.agents.builder.main.service.IDatasetService;
import com.agents.builder.main.service.IModelService;
import jakarta.servlet.http.HttpServletRequest;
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
import com.agents.builder.main.domain.vo.ApplicationVo;
import com.agents.builder.main.domain.bo.ApplicationBo;
import com.agents.builder.main.service.IApplicationService;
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
@RequestMapping("/application")
public class ApplicationController extends BaseController {

    private final IApplicationService applicationService;

    private final IApplicationDatasetMappingService applicationDatasetMappingService;

    private final IModelService modelService;
    /**
     * 查询列表
     */
    @SaCheckPermission("main:application:list")
    @GetMapping
    public R<List<ApplicationVo>> list(ApplicationBo bo) {
        return R.ok(applicationService.queryList(bo));
    }


    @SaCheckPermission("main:application:list")
    @GetMapping("/{pageNum}/{pageSize}")
    public TableDataInfo<ApplicationVo> page(@PathVariable Integer pageNum, @PathVariable Integer pageSize,
                                             ApplicationBo bo, PageQuery pageQuery) {
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        return applicationService.queryPageList(bo, pageQuery);
    }


    /**
     * 获取详细信息
     *
     * @param 主键
     */
    @SaCheckPermission("main:application:query")
    @GetMapping("/{id}")
    public R<ApplicationVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(applicationService.queryById(id));
    }

    /**
     * 获取详细信息
     *
     * @param 主键
     */
    @SaCheckPermission("main:application:query")
    @GetMapping("/profile")
    public R<ApplicationVo> getProfile() {
        return R.ok(applicationService.getProfile());
    }


    @SaCheckPermission("main:application:query")
    @GetMapping("/embed")
    public void embed(@NotNull(message = "主键不能为空")
                                    @RequestParam(name = "application_id") Long id, HttpServletRequest request) {
        applicationService.embed(id,request);
    }


    @SaCheckPermission("main:application:query")
    @GetMapping("/{id}/hit_test")
    public R<ParagraphVo> hitTest(HitTestDto dto) {
        return R.ok(applicationService.hitTest(dto));
    }


    @SaCheckPermission("main:application:query")
    @GetMapping("/{appId}/list_dataset")
    public R<List<ApplicationDatasetMappingVo>> getDataset(@PathVariable Long appId) {
        return R.ok(applicationDatasetMappingService.queryList(ApplicationDatasetMappingBo.builder().applicationId(appId).build()));
    }

    @SaCheckPermission("main:application:query")
    @GetMapping("/{appId}/model")
    public R<ModelVo> getModel(@PathVariable Long appId) {
        ApplicationVo applicationVo = applicationService.queryById(appId);
        Assert.notNull(applicationVo,"应用不存在");
        return R.ok(modelService.queryById(applicationVo.getModelId()));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:application:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationBo bo) {
        return toAjax(applicationService.insertByBo(bo));
    }


    @PostMapping("/authentication")
    public R<?> auth(@RequestBody ApplicationAccessTokenBo bo){
        return R.ok(applicationService.auth(bo.getAccessToken()));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:application:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{id}")
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationBo bo) {
        return toAjax(applicationService.updateByBo(bo));
    }


    @SaCheckPermission("main:application:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{id}/edit_icon")
    public R<Void> editIcon(@Validated(EditGroup.class)  ApplicationBo bo) {
        return toAjax(applicationService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */
    @SaCheckPermission("main:application:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long ids) {
        return toAjax(applicationService.deleteWithValidByIds(List.of(ids), true));
    }
}
