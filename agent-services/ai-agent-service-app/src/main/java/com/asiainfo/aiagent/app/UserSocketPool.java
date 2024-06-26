package com.asiainfo.aiagent.app;

import cn.hutool.core.collection.CollUtil;
import com.asiainfo.aiagent.app.endpoint.SocketPointChatStream;


import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author WuHao
 * @since 2023/8/21 16:42
 */
public class UserSocketPool {

    public static final ConcurrentHashMap<String, Map<String, SocketPointChatStream>> CACHE = new ConcurrentHashMap<>();

    public static Map<String, SocketPointChatStream> get(String userId) {
        return CACHE.get(userId);
    }

    public static SocketPointChatStream get(String userId, String sessionId) {
        Map<String, SocketPointChatStream> map = CACHE.get(userId);
        if (CollUtil.isEmpty(map)) {
            return null;
        }
        return map.get(sessionId);
    }

    public static void add(String userId, SocketPointChatStream session) {
        if (!CACHE.containsKey(userId)) {
            CACHE.put(userId, new HashMap<>());
        }
        CACHE.get(userId).put(session.getSession().getId(), session);
    }

    public static void remove(String userId, String sessionId) {
        Map<String, SocketPointChatStream> map = CACHE.get(userId);
        if (CollUtil.isEmpty(map)) {
            CACHE.remove(userId);
        } else {
            map.remove(sessionId);
        }
    }

}
