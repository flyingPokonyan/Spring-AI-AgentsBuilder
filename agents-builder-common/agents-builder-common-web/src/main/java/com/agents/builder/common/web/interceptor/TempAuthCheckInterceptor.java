package com.agents.builder.common.web.interceptor;

import cn.dev33.satoken.exception.BackResultException;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import com.agents.builder.common.core.constant.Constants;
import com.agents.builder.common.core.constant.HttpStatus;
import com.agents.builder.common.satoken.utils.LoginHelper;
import com.agents.builder.common.web.config.properties.SecurityProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@RequiredArgsConstructor
public class TempAuthCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Boolean isTemp = (Boolean) StpUtil.getStpLogic().getExtra(Constants.TEMP_TOKEN);
        if (isTemp==null || !isTemp){
            return true;
        }
        response.setStatus(HttpStatus.UNAUTHORIZED);
        return false;
    }
}
