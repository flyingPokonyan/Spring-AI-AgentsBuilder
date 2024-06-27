//package com.asiainfo.aiagent.app;
//
//import cn.hutool.core.collection.CollUtil;
//import com.asiainfo.aiagent.app.endpoint.SocketPointChatStream;
//
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
///**
// * @author WuHao
// * @since 2023/8/21 16:42
// */
//public class UserSocketPool {
//
//    public static final ConcurrentHashMap<String,SocketPointChatStream> CACHE = new ConcurrentHashMap<>();
//
//
//    public static Boolean exist(String userId){
//        return CACHE.containsKey(userId);
//    }
//
//    public static SocketPointChatStream get(String userId) {
//        return CACHE.get(userId);
//    }
//
//
//
//    public static void add(String userId, SocketPointChatStream session) {
//        CACHE.put(userId, session);
//    }
//
//    public static void remove(String userId, String sessionId) {
//        CACHE.remove(userId);
//    }
//
//}
