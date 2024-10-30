package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;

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
import com.asiainfo.aiagent.knowledge.domain.vo.AppKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.bo.AppKnowledgeBo;
import com.asiainfo.aiagent.knowledge.service.IAppKnowledgeService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 应用知识库关联
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/appKnowledge")
public class AppKnowledgeController extends BaseController {

    private final IAppKnowledgeService appKnowledgeService;

    /**
     * 查询应用知识库关联列表
     */
    @SaCheckPermission("app:appKnowledge:list")
    @GetMapping("/list")
    public TableDataInfo<AppKnowledgeVo> list(AppKnowledgeBo bo, PageQuery pageQuery) {
        return appKnowledgeService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出应用知识库关联列表
     */
    @SaCheckPermission("app:appKnowledge:export")
    @Log(title = "应用知识库关联", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppKnowledgeBo bo, HttpServletResponse response) {
        List<AppKnowledgeVo> list = appKnowledgeService.queryList(bo);
        ExcelUtil.exportExcel(list, "应用知识库关联", AppKnowledgeVo.class, response);
    }

    /**
     * 获取应用知识库关联详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("app:appKnowledge:query")
    @GetMapping("/{id}")
    public R<AppKnowledgeVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(appKnowledgeService.queryById(id));
    }

    /**
     * 新增应用知识库关联
     */
    @SaCheckPermission("app:appKnowledge:add")
    @Log(title = "应用知识库关联", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AppKnowledgeBo bo) {
        return toAjax(appKnowledgeService.insertByBo(bo));
    }

    /**
     * 修改应用知识库关联
     */
    @SaCheckPermission("app:appKnowledge:edit")
    @Log(title = "应用知识库关联", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AppKnowledgeBo bo) {
        return toAjax(appKnowledgeService.updateByBo(bo));
    }

    /**
     * 删除应用知识库关联
     *
     * @param ids 主键串
     */
    @SaCheckPermission("app:appKnowledge:remove")
    @Log(title = "应用知识库关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(appKnowledgeService.deleteWithValidByIds(List.of(ids), true));
    }
}
