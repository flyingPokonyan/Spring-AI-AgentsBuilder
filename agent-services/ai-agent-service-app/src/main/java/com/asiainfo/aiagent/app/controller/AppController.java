package com.asiainfo.aiagent.app.controller;

import java.util.List;

import com.asiainfo.aiagent.app.domain.dto.EmbedDto;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.asiainfo.aiagent.common.web.annotation.RepeatSubmit;
import com.asiainfo.aiagent.common.web.annotation.Log;
import com.asiainfo.aiagent.common.web.core.BaseController;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.core.domain.R;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.common.core.excel.utils.ExcelUtil;
import com.asiainfo.aiagent.app.domain.vo.AppVo;
import com.asiainfo.aiagent.app.domain.bo.AppBo;
import com.asiainfo.aiagent.app.service.IAppService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 应用
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/app")
public class AppController extends BaseController {

    private final IAppService appService;



    /**
     * 命中测试
     *
     * @param dto dto
     * @return {@link R}<{@link List}<{@link SearchVo}>>
     */
    @GetMapping("/hitTest")
    public R<List<SearchVo>> hitTest(SearchDto dto) {
        return R.ok(appService.hitTest(dto));
    }

    /**
     * 查询应用列表
     */
    @SaCheckPermission("app:app:list")
    @GetMapping("/list")
    public TableDataInfo<AppVo> list(AppBo bo, PageQuery pageQuery) {
        return appService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出应用列表
     */
    @SaCheckPermission("app:app:export")
    @Log(title = "应用", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppBo bo, HttpServletResponse response) {
        List<AppVo> list = appService.queryList(bo);
        ExcelUtil.exportExcel(list, "应用", AppVo.class, response);
    }

    /**
     * 获取应用详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:app:query")
    @GetMapping("/{id}")
    public R<AppVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(appService.queryById(id));
    }

    @GetMapping("/embed")
    public void embed(@Validated EmbedDto dto, HttpServletResponse response) {
        appService.embed(dto,response);
    }




    /**
     * 新增应用
     */
    @SaCheckPermission("app:app:add")
    @Log(title = "应用", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<AppVo> add(@Validated(AddGroup.class) @RequestBody AppBo bo) {
        return R.ok(appService.insertByBo(bo));
    }

    /**
     * 修改应用
     */
    @SaCheckPermission("app:app:edit")
    @Log(title = "应用", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AppBo bo) {
        return toAjax(appService.updateByBo(bo));
    }

    /**
     * 删除应用
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:app:remove")
    @Log(title = "应用", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(appService.deleteWithValidByIds(List.of(ids), true));
    }
}
