package com.agents.builder.main;

import cn.hutool.core.date.DateUtil;
import com.agents.builder.common.ai.annotation.Tool;
import com.agents.builder.common.ai.strategy.impl.OpenaiChatModelBuilder;
import com.agents.builder.common.core.utils.SpringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.function.DefaultFunctionCallbackResolver;
import org.springframework.ai.model.function.FunctionCallbackWrapper;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import javax.swing.*;
import java.util.Map;

@SpringBootTest
public class ChatTest {


    @Autowired
    private OpenaiChatModelBuilder openaiChatModelBuilder;

    @Test
    void testChat() {

        Map<String, Object> beansWithAnnotation = SpringUtils.getApplicationContext().getBeansWithAnnotation(Tool.class);
        System.out.println(beansWithAnnotation);
        String[] functions = beansWithAnnotation.keySet().toArray(new String[0]);

        String prompt = """
                已知信息：
                用户问题：现在是几点？
                回答要求：
                 - 请使用中文回答用户问题
                """;
        ChatModel chatModel = openaiChatModelBuilder.getChatModel("sk-03547fc46add4791a119499f886eb8df", "https://api.deepseek.com", "deepseek-chat");
        String content = ChatClient.builder(chatModel)
                .build().prompt().functions(functions).system("你是一个有用的助手").user(prompt)
                .call().content();


        System.out.println(content);


    }
}
