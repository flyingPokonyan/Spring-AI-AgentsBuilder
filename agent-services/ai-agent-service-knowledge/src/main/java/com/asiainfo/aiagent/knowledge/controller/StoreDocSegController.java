package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;

import com.asiainfo.aiagent.common.web.annotation.RateLimiter;
import com.asiainfo.aiagent.common.web.enums.LimitType;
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
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 文档片段
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/knowledge/segment")
public class StoreDocSegController extends BaseController {

    private final IStoreDocSegService storeDocSegService;

    /**
     * 查询文档片段列表
     */
    @SaCheckPermission("knowledge:segment:list")
    @GetMapping("/list")
    public TableDataInfo<StoreDocSegVo> list(StoreDocSegBo bo, PageQuery pageQuery) {
        return storeDocSegService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出文档片段列表
     */
    @SaCheckPermission("knowledge:segment:export")
    @Log(title = "文档片段", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreDocSegBo bo, HttpServletResponse response) {
        List<StoreDocSegVo> list = storeDocSegService.queryList(bo);
        ExcelUtil.exportExcel(list, "文档片段", StoreDocSegVo.class, response);
    }

    /**
     * 获取文档片段详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("knowledge:segment:query")
    @GetMapping("/{id}")
    public R<StoreDocSegVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(storeDocSegService.queryById(id));
    }

    /**
     * 新增文档片段
     */
    @SaCheckPermission("knowledge:segment:add")
    @Log(title = "文档片段", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StoreDocSegBo bo) {
        return toAjax(storeDocSegService.insertByBo(bo));
    }

    /**
     * 修改文档片段
     */
    @SaCheckPermission("knowledge:segment:edit")
    @Log(title = "文档片段", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @RateLimiter(count = 1, time = 3, message = "操作频率过高，请稍后再试",limitType = LimitType.IP)
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreDocSegBo bo) {
        return toAjax(storeDocSegService.updateByBo(bo));
    }

    /**
     * 删除文档片段
     *
     * @param ids 主键串
     */
    @SaCheckPermission("knowledge:segment:remove")
    @Log(title = "文档片段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(storeDocSegService.deleteWithValidByIds(List.of(ids), true));
    }
}
