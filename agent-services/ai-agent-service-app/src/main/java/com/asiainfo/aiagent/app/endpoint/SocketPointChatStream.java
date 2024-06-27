//package com.asiainfo.aiagent.app.endpoint;
//
//
//import cn.hutool.core.util.StrUtil;
//import cn.hutool.json.JSON;
//import cn.hutool.json.JSONUtil;
//import com.asiainfo.aiagent.app.UserSocketPool;
//import com.asiainfo.aiagent.app.config.WebSocketServerConfig;
//import com.asiainfo.aiagent.app.domain.dto.WebsocketMessageDTO;
//import com.asiainfo.aiagent.common.core.utils.DateUtils;
//import jakarta.websocket.*;
//import jakarta.websocket.server.PathParam;
//import jakarta.websocket.server.ServerEndpoint;
//import lombok.RequiredArgsConstructor;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
//import org.springframework.stereotype.Component;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.util.Date;
//import java.util.Map;
//import java.util.Objects;
//import java.util.concurrent.CompletableFuture;
//
///**
// * sock point chat stream
// *
// * @author Angus
// * @date 2024/06/25
// */
//@Component
//@Slf4j
//@ServerEndpoint(value = "/ws/chat/stream", configurator = WebSocketServerConfig.class)
//@RequiredArgsConstructor
//public class SocketPointChatStream {
//
//    public static final String PING = "ping";
//
//    public static final String PONG = "pong";
//
//    public static final String CHAT = "chat";
//
//    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
//
//    private Session session;
//
//    private String userId;
//
//    private Date connectDate;
//
//    private Date connectCreateTime;
//
//    private InputStream inputStream;
//
//
//    /**
//     * 连接建立成功调用的方法
//     */
//    @OnOpen
//    public void onOpen(Session session, EndpointConfig conf) throws IOException {
//        if (StrUtil.isEmpty(userId)) {
//            session.close();
//            return;
//        }
//        Map<String, Object> userProperties = conf.getUserProperties();
//        this.session = session;
//        this.userId = (String) userProperties.get(WebSocketServerConfig.USER_ID);
//        this.connectDate = DateUtils.getNowDate();
//        this.connectCreateTime = DateUtils.getNowDate();
//        UserSocketPool.add(this.userId, this);
//        sendMessage("connect success!");
//    }
//
//    /**
//     * 收到客户端消息后调用的方法
//     */
//    @OnMessage
//    public void onMessage(String message, Session session) {
//
//        WebsocketMessageDTO messageDTO = JSONUtil.parseObj(message).toBean(WebsocketMessageDTO.class);
//
//        switch (messageDTO.getType()){
//            // 心跳消息
//            case PING:
//                sendMessage(PONG);
//                break;
//            case CHAT:
//
//
//                // todo 处理消息
////                sendStreamMessage();
//                // 保存记录
//                break;
//            default:
//                break;
//        }
//
//
//    }
//
//    private void sendStreamMessage(InputStream is) throws IOException {
//        SocketPointChatStream websocket = UserSocketPool.get(userId);
//        websocket.inputStream = is;
//        CompletableFuture.runAsync(websocket::sendMessageWithInputSteam, threadPoolTaskExecutor);
//    }
//
//    @SneakyThrows
//    private void sendMessage(String message) {
//        SocketPointChatStream websocket = UserSocketPool.get(userId);
//        if (Objects.isNull(websocket)) {
//            throw new RuntimeException("The websocket does not exists or has been closed.");
//        }
//        websocket.session.getBasicRemote().sendText(message);
//    }
//
//
//    private void sendMessageWithInputSteam() {
//        String message;
//        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(this.inputStream));
//        try {
//            while ((message = bufferedReader.readLine()) != null) {
//                if (UserSocketPool.exist(userId)) {
//                    this.session.getBasicRemote().sendText(message);
//                }
//            }
//        } catch (IOException e) {
//            log.warn("SendMessage failed {}", e.getMessage());
//        } finally {
//            this.closeInputStream();
//        }
//    }
//
//
//    /**
//     * 连接关闭调用的方法
//     */
//    @OnClose
//    public void onClose() {
//        this.closeSession();
//    }
//
//
//    @OnError
//    public void onError(Session session, Throwable throwable) throws IOException {
//        this.closeSession();
//        throwable.printStackTrace();
//    }
//
//
//    /**
//     * 关闭socket连接
//     */
//    public void closeSession() {
//        String sessionId = session.getId();
//        UserSocketPool.remove(this.userId, sessionId);
//        closeInputStream();
//        try {
//            session.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    private void closeInputStream() {
//        if (Objects.nonNull(inputStream)) {
//            try {
//                inputStream.close();
//            } catch (Exception e) {
//                log.warn("websocket close failed {}", e.getMessage());
//            }
//        }
//    }
//
//
//    public Session getSession() {
//        return session;
//    }
//
//    public String getUserId() {
//        return userId;
//    }
//
//    public Date getConnectDate() {
//        return connectDate;
//    }
//
//    public Date getConnectCreateTime() {
//        return connectCreateTime;
//    }
//}
