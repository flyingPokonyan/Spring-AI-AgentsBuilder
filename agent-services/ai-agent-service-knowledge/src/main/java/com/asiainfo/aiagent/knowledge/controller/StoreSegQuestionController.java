package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;

import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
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
import com.asiainfo.aiagent.knowledge.domain.vo.StoreSegQuestionVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreSegQuestionBo;
import com.asiainfo.aiagent.knowledge.service.IStoreSegQuestionService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 分段问题关联
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/knowledge/segQuestion")
public class StoreSegQuestionController extends BaseController {

    private final IStoreSegQuestionService storeSegQuestionService;

    /**
     * 查询问题关联的分段列表
     */
    @SaCheckPermission("knowledge:segQuestion:list")
    @GetMapping("/segment")
    public R<List<StoreDocSegVo>> segment(StoreSegQuestionBo bo, PageQuery pageQuery) {
        return R.ok(storeSegQuestionService.getSegmentList(bo, pageQuery));
    }

    /**
     * 查询分段问题关联列表
     */
    @SaCheckPermission("knowledge:segQuestion:list")
    @GetMapping("/list")
    public TableDataInfo<StoreSegQuestionVo> list(StoreSegQuestionBo bo, PageQuery pageQuery) {
        return storeSegQuestionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出分段问题关联列表
     */
    @SaCheckPermission("knowledge:segQuestion:export")
    @Log(title = "分段问题关联", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreSegQuestionBo bo, HttpServletResponse response) {
        List<StoreSegQuestionVo> list = storeSegQuestionService.queryList(bo);
        ExcelUtil.exportExcel(list, "分段问题关联", StoreSegQuestionVo.class, response);
    }

    /**
     * 获取分段问题关联详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("knowledge:segQuestion:query")
    @GetMapping("/{id}")
    public R<StoreSegQuestionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(storeSegQuestionService.queryById(id));
    }

    /**
     * 连接分段问题
     */
    @SaCheckPermission("knowledge:segQuestion:add")
    @Log(title = "分段问题关联", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/association")
    public R<Void> association(@Validated(AddGroup.class) @RequestBody StoreSegQuestionBo bo) {
        return toAjax(storeSegQuestionService.insertByBo(bo));
    }

    /**
     * 解除分段问题关联
     */
    @SaCheckPermission("knowledge:segQuestion:remove")
    @Log(title = "分段问题关联", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/unAssociation")
    public R<Void> unAssociation(@Validated(AddGroup.class) @RequestBody StoreSegQuestionBo bo) {
        return toAjax(storeSegQuestionService.delete(bo));
    }

    /**
     * 新增问题与分段问题关联
     */
    @SaCheckPermission("knowledge:segQuestion:add")
    @Log(title = "问题与分段问题关联", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/withQuestion")
    public R<Void> addAll(@Validated(AddGroup.class) @RequestBody StoreSegQuestionBo bo) {
        return toAjax(storeSegQuestionService.addWithQuestion(bo));
    }

    /**
     * 修改分段问题关联
     */
    @SaCheckPermission("knowledge:segQuestion:edit")
    @Log(title = "分段问题关联", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreSegQuestionBo bo) {
        return toAjax(storeSegQuestionService.updateByBo(bo));
    }

    /**
     * 删除分段问题关联
     *
     * @param ids 主键串
     */
    @SaCheckPermission("knowledge:segQuestion:remove")
    @Log(title = "分段问题关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long id) {
        return toAjax(storeSegQuestionService.deleteById(id));
    }
}
