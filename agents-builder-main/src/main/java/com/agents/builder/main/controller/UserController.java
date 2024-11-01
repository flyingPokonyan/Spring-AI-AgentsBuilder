package com.agents.builder.main.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaIgnore;
import com.agents.builder.common.core.domain.model.LoginBody;
import com.agents.builder.common.core.domain.model.LoginUser;
import com.agents.builder.common.core.domain.model.PasswordLoginBody;
import com.agents.builder.common.satoken.utils.LoginHelper;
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
import com.agents.builder.main.domain.vo.UserVo;
import com.agents.builder.main.domain.bo.UserBo;
import com.agents.builder.main.service.IUserService;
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
@RequestMapping("/user")
public class UserController extends BaseController {

    private final IUserService userService;

    @PostMapping("/login")
    @SaIgnore
    public R<String> login(@RequestBody @Validated PasswordLoginBody loginBody) {
        return R.ok("登录成功",userService.login(loginBody));
    }



    /**
     * 查询列表
     */
    @SaCheckPermission("main:user:list")
    @GetMapping("/list")
    public TableDataInfo<UserVo> list(UserBo bo, PageQuery pageQuery) {
        return userService.queryPageList(bo, pageQuery);
    }


    /**
     * 获取详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("main:user:query")
    @GetMapping
    public R<LoginUser> getLoginUser() {
        return R.ok(LoginHelper.getLoginUser());
    }

    /**
     * 获取详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("main:user:query")
    @GetMapping("/{id}")
    public R<UserVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(userService.queryById(id));
    }

    /**
     * 新增
     */
    @SaCheckPermission("main:user:add")
    @Log(title = "", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody UserBo bo) {
        return toAjax(userService.insertByBo(bo));
    }

    /**
     * 修改
     */
    @SaCheckPermission("main:user:edit")
    @Log(title = "", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody UserBo bo) {
        return toAjax(userService.updateByBo(bo));
    }

    /**
     * 删除
     *
     * @param ids 主键串
     */
    @SaCheckPermission("main:user:remove")
    @Log(title = "", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(userService.deleteWithValidByIds(List.of(ids), true));
    }
}
