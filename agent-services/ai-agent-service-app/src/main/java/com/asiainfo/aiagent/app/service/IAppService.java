package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.dto.EmbedDto;
import com.asiainfo.aiagent.app.domain.vo.AppVo;
import com.asiainfo.aiagent.app.domain.bo.AppBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collection;
import java.util.List;

/**
 * 应用Service接口
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
public interface IAppService {

    /**
     * 查询应用
     */
    AppVo queryById(Long id);

    /**
     * 查询应用列表
     */
    TableDataInfo<AppVo> queryPageList(AppBo bo, PageQuery pageQuery);

    /**
     * 查询应用列表
     */
    List<AppVo> queryList(AppBo bo);

    /**
     * 新增应用
     */
    AppVo insertByBo(AppBo bo);

    /**
     * 修改应用
     */
    Boolean updateByBo(AppBo bo);

    /**
     * 校验并批量删除应用信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<SearchVo> hitTest(SearchDto dto);

    App getBySessionId(Long sessionId);

    App getById(Long appId);

    void embed(EmbedDto dto,HttpServletResponse response);
}
