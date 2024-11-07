package com.agents.builder.main.node;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.core.utils.SpringUtils;
import com.agents.builder.common.core.workflow.chain.Chain;
import com.agents.builder.common.core.workflow.node.ChainNode;
import com.agents.builder.common.core.workflow.node.NodeResult;
import com.agents.builder.main.memory.AiMessageChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class QuestionNode extends ChainNode {

    private static ChatClient chatClient = SpringUtils.getBean(ChatClient.class);

    protected static AiMessageChatMemory chatMemory = SpringUtils.getBean(AiMessageChatMemory.class);

    public QuestionNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }

    @Override
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 Question 节点 data: {}",nodeData);
        thisChain = chain;

        long startTime = System.currentTimeMillis();

        Integer maxHisWindow = (Integer) nodeData.get("dialogue_number");

        String system = (String) nodeData.get("system");

        String promptTemplate = system + System.lineSeparator()+ (String) nodeData.get("prompt");

        String prompt = setGolabalProperties(promptTemplate);


        List<Message> historyMessage = getHistoryMessage(maxHisWindow);
        historyMessage.add(new UserMessage(prompt));

        ChatClient.ChatClientRequestSpec request = chatClient.prompt()
                .messages(historyMessage);

        String answer = "";

        Flux<ChatResponse> streamAnswer = null;

        if (chain.isEnd()) {
            streamAnswer = request.stream().chatResponse();
        } else {
            answer = request.call().content();
            log.info("workflow==> 优化后的问题: {}", answer);
        }

        return new NodeResult(Map.of("prompt", prompt,
                "question", prompt,
                "prompt", prompt,
                "history_message", CollUtil.sub(historyMessage, 0, historyMessage.size()-1),
                "message_list", historyMessage,
                "result", answer,
                "answer",answer,
                "start_time", startTime
        ), Map.of(), streamAnswer);
    }

    @Override
    public void validate(Chain chain) {

    }

    @Override
    public Map<String, Object> getDetails(Integer index) {
        HashMap<String, Object> map = new HashMap<>() {
            {
                put("system", nodeData.get("system"));
                put("question", context.get("question"));
                put("answer", context.get("answer"));
                put("message_tokens", context.get("message_tokens"));
                put("answer_tokens", context.get("answer_tokens"));
                put("history_message", context.get("history_message"));
                put("index", index);
            }
        };
        map.putAll(commonDetails());
        return map;
    }

    protected List<Message> getHistoryMessage(Integer maxHisWindow){
        if (maxHisWindow<=0){
            return new ArrayList<Message>();
        }
        String sessionId = (String) thisChain.getGlobalData().get("session_id");
        return chatMemory.get(sessionId,maxHisWindow);
    }
}
