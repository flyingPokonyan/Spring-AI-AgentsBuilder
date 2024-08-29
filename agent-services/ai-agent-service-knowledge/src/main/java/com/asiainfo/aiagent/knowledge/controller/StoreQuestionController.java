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
import com.asiainfo.aiagent.knowledge.domain.vo.StoreQuestionVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreQuestionBo;
import com.asiainfo.aiagent.knowledge.service.IStoreQuestionService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 问题
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/knowledge/question")
public class StoreQuestionController extends BaseController {

    private final IStoreQuestionService storeQuestionService;

    /**
     * 查询问题列表
     */
    @SaCheckPermission("knowledge:question:list")
    @GetMapping("/list")
    public TableDataInfo<StoreQuestionVo> list(StoreQuestionBo bo, PageQuery pageQuery) {
        return storeQuestionService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出问题列表
     */
    @SaCheckPermission("knowledge:question:export")
    @Log(title = "问题", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreQuestionBo bo, HttpServletResponse response) {
        List<StoreQuestionVo> list = storeQuestionService.queryList(bo);
        ExcelUtil.exportExcel(list, "问题", StoreQuestionVo.class, response);
    }

    /**
     * 获取问题详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("knowledge:question:query")
    @GetMapping("/{id}")
    public R<StoreQuestionVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(storeQuestionService.queryById(id));
    }

    /**
     * 新增问题
     */
    @SaCheckPermission("knowledge:question:add")
    @Log(title = "问题", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StoreQuestionBo bo) {
        return toAjax(storeQuestionService.insertByBo(bo));
    }

    /**
     * 修改问题
     */
    @SaCheckPermission("knowledge:question:edit")
    @Log(title = "问题", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreQuestionBo bo) {
        return toAjax(storeQuestionService.updateByBo(bo));
    }

    /**
     * 删除问题
     *
     * @param ids 主键串
     */
    @SaCheckPermission("knowledge:question:remove")
    @Log(title = "问题", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(storeQuestionService.deleteWithValidByIds(List.of(ids), true));
    }
}
