package com.agents.builder.main.task;

import com.agents.builder.main.service.IApplicationChatRecordService;
import com.agents.builder.main.service.IApplicationChatService;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.lock.executor.RedissonLockExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ChatTask {

    private final IApplicationChatService applicationChatService;

    private final LockTemplate lockTemplate;
    @Scheduled(cron = "0 0 1 * * ? ")
    @Async
    public void cleanExpiredChatSessions() {
        final LockInfo lockInfo = lockTemplate.lock("cleanExpiredChatSessions", 30000L, 0L, RedissonLockExecutor.class);
        if (null == lockInfo) {
            log.error("===========任务已在其他节点执行========");
            return;
        }
        try {
            log.info("=========清除过期的会话===============");
            applicationChatService.cleanExpiredChat();
        } finally {
            lockTemplate.releaseLock(lockInfo);
        }
    }
}
