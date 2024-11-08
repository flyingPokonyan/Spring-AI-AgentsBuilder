package com.agents.builder.main.controller;

import java.util.List;

import com.agents.builder.main.domain.bo.ApplicationBo;
import lombok.RequiredArgsConstructor;
import jakarta.validation.constraints.*;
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
import com.agents.builder.main.domain.vo.ApplicationChatVo;
import com.agents.builder.main.domain.bo.ApplicationChatBo;
import com.agents.builder.main.service.IApplicationChatService;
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
public class ApplicationChatController extends BaseController {

    private final IApplicationChatService applicationChatService;

    @PostMapping("/chat/open")
    public R<String> tempOpen(@RequestBody ApplicationBo bo){
        return R.ok("成功",applicationChatService.tempOpen(bo));
    }

    @GetMapping("/{appId}/chat/open")
    public R<String> clientOpen(@PathVariable Long appId){
        return R.ok("成功",applicationChatService.clientOpen(appId));
    }

    /**
     * 查询列表
     */
    @GetMapping("/{appId}/chat/{pageNum}/{pageSize}")
    public TableDataInfo<ApplicationChatVo> list(@PathVariable Integer pageNum,
                                                 @PathVariable Integer pageSize,
                                                 @PathVariable Long appId,
                                                 ApplicationChatBo bo, PageQuery pageQuery) {
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        bo.setApplicationId(appId);
        return applicationChatService.queryPageList(bo, pageQuery);
    }

    @GetMapping("/{appId}/chat/client/{pageNum}/{pageSize}")
    public TableDataInfo<ApplicationChatVo> getClientList(@PathVariable Integer pageNum,
                                                 @PathVariable Integer pageSize,
                                                 @PathVariable Long appId,
                                                 ApplicationChatBo bo, PageQuery pageQuery) {
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        bo.setApplicationId(appId);
        return applicationChatService.queryPageList(bo, pageQuery);
    }


    /**
     * 获取详细信息
     *
     * @param 主键
     */

    @GetMapping("/chat/{id}")
    public R<ApplicationChatVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(applicationChatService.queryById(id));
    }

    /**
     * 新增
     */

    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/chat")
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ApplicationChatBo bo) {
        return toAjax(applicationChatService.insertByBo(bo));
    }

    /**
     * 修改
     */

    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/chat")
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ApplicationChatBo bo) {
        return toAjax(applicationChatService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param createTimes 主键串
     */

    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/chat/{ids}")
    public R<Void> remove(@NotNull(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(applicationChatService.deleteWithValidByIds(List.of(ids), true));
    }

    @DeleteMapping("{appId}/chat/client/{ids}")
    public R<Void> removeClient(@NotNull(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(applicationChatService.deleteWithValidByIds(List.of(ids), true));
    }
}
