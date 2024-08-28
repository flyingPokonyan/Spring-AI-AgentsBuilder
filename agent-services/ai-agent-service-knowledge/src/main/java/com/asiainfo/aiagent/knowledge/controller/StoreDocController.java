package com.asiainfo.aiagent.knowledge.controller;

import java.util.List;
import java.util.stream.Collectors;

import cn.hutool.json.JSONUtil;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.dto.UploadDocDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.strategy.context.DocSplitContext;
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
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.service.IStoreDocService;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

/**
 * 知识库文档
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/knowledge/doc")
public class StoreDocController extends BaseController {

    private final IStoreDocService storeDocService;

    private final DocSplitContext docSplitContext;


    /**
     * 文档拆分
     *
     * @param dto dto
     * @return {@link R}<{@link List}<{@link StoreDocSegVo}>>
     */
    @PostMapping("/split")
    public R<List<StoreDocVo>> split(@Validated SplitDto dto) {
        return R.ok(docSplitContext.getService(dto.getSplitStrategy(),
                ()-> new ServiceException("暂不支持此拆分策略"))
                .split(dto));
    }

    /**
     * 导出文档模版
     *
     * @param response response
     */
    @GetMapping("/template/export")
    public void templateExport(HttpServletResponse response) {
        storeDocService.templateExport(response);
    }

    /**
     * 查询知识库文档列表
     */
    @SaCheckPermission("knowledge:doc:list")
    @GetMapping("/list")
    public TableDataInfo<StoreDocVo> list(StoreDocBo bo, PageQuery pageQuery) {
        return storeDocService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出知识库文档列表
     */
    @SaCheckPermission("knowledge:doc:export")
    @Log(title = "知识库文档", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreDocBo bo, HttpServletResponse response) {
        List<StoreDocVo> list = storeDocService.queryList(bo);
        ExcelUtil.exportExcel(list, "知识库文档", StoreDocVo.class, response);
    }

    /**
     * 获取知识库文档详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("knowledge:doc:query")
    @GetMapping("/{id}")
    public R<StoreDocVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(storeDocService.queryById(id));
    }

    /**
     * 批量新增知识库文档
     */
    @SaCheckPermission("knowledge:doc:add")
    @Log(title = "知识库文档", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public R<Void> batchAdd(@Validated(AddGroup.class) @RequestBody UploadDocDto dto) {
        dto.getDocuments().forEach(doc->{
            doc.setType(dto.getDocType());
            doc.setKnowledgeId(dto.getKnowledgeId());
            doc.setSegTitleAsQuestion(dto.getSegTitleAsQuestion());
        });
        return toAjax(storeDocService.insertBatchByBo(dto.getDocuments()));
    }

    /**
     * 新增知识库文档
     */
    @SaCheckPermission("knowledge:doc:add")
    @Log(title = "知识库文档", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StoreDocBo bo) {
        return toAjax(storeDocService.insertByBo(bo));
    }

    /**
     * 新增qa文档
     */
    @SaCheckPermission("knowledge:doc:add")
    @Log(title = "知识库文档", businessType = BusinessType.INSERT)
    @PostMapping("/qa")
    public R<Void> addQa(@Validated(AddGroup.class) StoreDocBo bo) {
        List<StoreDocBo> docBoList = docSplitContext.getService(SplitType.DEFAULT_QA.getDocType(),
                        () -> new ServiceException("暂不支持此拆分策略"))
                .split(SplitDto.builder()
                        .file(bo.getFile())
                        .splitStrategy(SplitType.DEFAULT_QA.getDocType()).build())
                .stream().map(item -> {
                    StoreDocBo storeDocBo = JSONUtil.parseObj(JSONUtil.toJsonStr(item)).toBean(StoreDocBo.class);
                    storeDocBo.setKnowledgeId(bo.getKnowledgeId());
                    storeDocBo.setType(SplitType.DEFAULT_QA.getDocType());
                    return storeDocBo;
                }).collect(Collectors.toList());

        return toAjax(storeDocService.insertBatchByBo(docBoList));
    }

    /**
     * 修改知识库文档
     */
    @SaCheckPermission("knowledge:doc:edit")
    @Log(title = "知识库文档", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreDocBo bo) {
        return toAjax(storeDocService.updateByBo(bo));
    }

    /**
     * 删除知识库文档
     *
     * @param ids 主键串
     */
    @SaCheckPermission("knowledge:doc:remove")
    @Log(title = "知识库文档", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(storeDocService.deleteWithValidByIds(List.of(ids), true));
    }
}
