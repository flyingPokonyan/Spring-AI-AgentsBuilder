//package com.asiainfo.aiagent.app.config;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.websocket.HandshakeResponse;
//import jakarta.websocket.server.HandshakeRequest;
//import jakarta.websocket.server.ServerEndpointConfig;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import org.springframework.web.context.request.RequestContextHolder;
//import org.springframework.web.context.request.ServletRequestAttributes;
//
//
//
//@Component
//@Slf4j
//public class WebSocketServerConfig extends ServerEndpointConfig.Configurator {
//
//    public static String USER_ID = "userId";
//
//    @Override
//    public boolean checkOrigin(String originHeaderValue) {
//        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
//        HttpServletRequest request = servletRequestAttributes.getRequest();
//        // 添加鉴权等逻辑
//        return true;
//    }
//    @Override
//    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
//        try {
//            String firstFoundHeader = request.getHeaders().get(USER_ID.toLowerCase()).get(0);
//            sec.getUserProperties().put(USER_ID, firstFoundHeader);
//        } catch (Exception e) {
//            log.error("获取用户身份失败");
//            throw e;
//        }
//    }
//}
