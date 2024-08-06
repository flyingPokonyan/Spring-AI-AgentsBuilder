package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;

import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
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
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreKnowledgeBo;
import com.asiainfo.aiagent.knowledge.service.IStoreKnowledgeService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 知识库
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/knowledge/knowledge")
public class StoreKnowledgeController extends BaseController {

    private final IStoreKnowledgeService storeKnowledgeService;

    /**
     * 命中测试
     *
     * @param dto dto
     * @return {@link R}<{@link List}<{@link SearchVo}>>
     */
    @SaCheckPermission("knowledge:knowledge:list")
    @GetMapping("/hitTest")
    public R<List<SearchVo>> hitTest(SearchDto dto) {
        return R.ok(storeKnowledgeService.search(dto));
    }

    /**
     * 查询知识库列表
     */
    @SaCheckPermission("knowledge:knowledge:list")
    @GetMapping("/list")
    public TableDataInfo<StoreKnowledgeVo> list(StoreKnowledgeBo bo, PageQuery pageQuery) {
        return storeKnowledgeService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出知识库列表
     */
    @SaCheckPermission("knowledge:knowledge:export")
    @Log(title = "知识库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreKnowledgeBo bo, HttpServletResponse response) {
        List<StoreKnowledgeVo> list = storeKnowledgeService.queryList(bo);
        ExcelUtil.exportExcel(list, "知识库", StoreKnowledgeVo.class, response);
    }

    /**
     * 获取知识库详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("knowledge:knowledge:query")
    @GetMapping("/{id}")
    public R<StoreKnowledgeVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(storeKnowledgeService.queryById(id));
    }

    /**
     * 新增知识库
     */
    @SaCheckPermission("knowledge:knowledge:add")
    @Log(title = "知识库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<StoreKnowledgeVo> add(@Validated(AddGroup.class) @RequestBody StoreKnowledgeBo bo) {
        return R.ok(storeKnowledgeService.insertByBo(bo));
    }


    /**
     * 新增qa知识库
     */
    @SaCheckPermission("knowledge:knowledge:add")
    @Log(title = "知识库", businessType = BusinessType.INSERT)
    @PostMapping("/qa")
    public R<StoreKnowledgeVo> addQa(@Validated(AddGroup.class) StoreKnowledgeBo bo) {
        return R.ok(storeKnowledgeService.insertQaByBo(bo));
    }


    /**
     * 修改知识库
     */
    @SaCheckPermission("knowledge:knowledge:edit")
    @Log(title = "知识库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreKnowledgeBo bo) {
        return toAjax(storeKnowledgeService.updateByBo(bo));
    }

    /**
     * 删除知识库
     *
     * @param ids 主键串
     */
    @SaCheckPermission("knowledge:knowledge:remove")
    @Log(title = "知识库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(storeKnowledgeService.deleteWithValidByIds(List.of(ids), true));
    }
}
