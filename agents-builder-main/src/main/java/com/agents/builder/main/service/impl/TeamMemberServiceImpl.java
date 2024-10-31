package com.agents.builder.main.service.impl;

import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.agents.builder.main.domain.bo.TeamMemberBo;
import com.agents.builder.main.domain.vo.TeamMemberVo;
import com.agents.builder.main.domain.TeamMember;
import com.agents.builder.main.mapper.TeamMemberMapper;
import com.agents.builder.main.service.ITeamMemberService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * Service业务层处理
 *
 * @author Angus
 * @date 2024-10-31
 */
@RequiredArgsConstructor
@Service
public class TeamMemberServiceImpl implements ITeamMemberService {

    private final TeamMemberMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public TeamMemberVo queryById(Date createTime){
        return baseMapper.selectVoById(createTime);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<TeamMemberVo> queryPageList(TeamMemberBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TeamMember> lqw = buildQueryWrapper(bo);
        Page<TeamMemberVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<TeamMemberVo> queryList(TeamMemberBo bo) {
        LambdaQueryWrapper<TeamMember> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TeamMember> buildQueryWrapper(TeamMemberBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TeamMember> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getTeamId() != null, TeamMember::getTeamId, bo.getTeamId());
        lqw.eq(bo.getUserId() != null, TeamMember::getUserId, bo.getUserId());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(TeamMemberBo bo) {
        TeamMember add = MapstructUtils.convert(bo, TeamMember.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCreateTime(add.getCreateTime());
        }
        return flag;
    }

    /**
     * 修改
     */
    @Override
    public Boolean updateByBo(TeamMemberBo bo) {
        TeamMember update = MapstructUtils.convert(bo, TeamMember.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TeamMember entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Date> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
