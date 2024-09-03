package com.asiainfo.aiagent.app.workflow.node;

import cn.hutool.core.collection.CollUtil;
import com.asiainfo.aiagent.app.workflow.ChainNode;
import com.asiainfo.aiagent.app.workflow.NodeResult;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import com.asiainfo.aiagent.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class AgentNode extends ChainNode {

    private static ChatClient chatClient = SpringUtils.getBean(ChatClient.class);

    public AgentNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }


    @Override
    public NodeResult execute(Chain chain) {
        long startTime = System.currentTimeMillis();

        String promptTemplate = (String) nodeData.get("prompt");
        String system = (String) nodeData.get("system");
        promptTemplate = system + System.lineSeparator() + promptTemplate;
        Integer dialogueNumber = (Integer) nodeData.get("dialogue_number");
        thisChain = chain;
        log.info("workflow==> 开始执行Agent节点 data: {}",nodeData);

        // 获取历史会话

        // 构建提示词
        String prompt = setGolabalProperties(promptTemplate);
        log.info("workflow==> 构建后的提示词：{}", prompt);


        List<Message> historyMessage = getHistoryMessage(dialogueNumber);
        historyMessage.add(new UserMessage(prompt));

        ChatClient.ChatClientRequest request = chatClient.prompt()
                .messages(historyMessage);

        String answer = "";

        Flux<ChatResponse> streamAnswer = null;

        if (!chain.hasNext()) {
            streamAnswer = request.stream().chatResponse();
        } else {
            answer = request.call().content();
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
                put("index", index);
                put("question", context.get("question"));
                put("answer", context.get("answer"));
                put("message_tokens", context.get("message_tokens"));
                put("answer_tokens", context.get("answer_tokens"));
                put("history_message", context.get("history_message"));
            }
        };
        map.putAll(commonDetails());
        return map;
    }



}
