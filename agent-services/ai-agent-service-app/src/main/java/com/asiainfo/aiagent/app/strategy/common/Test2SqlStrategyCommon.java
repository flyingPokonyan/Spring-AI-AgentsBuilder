package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.advisor.Text2SqlAdvisor;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.VectorStore;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

import static com.asiainfo.aiagent.app.constants.PromptPart.TEXT2SQL_PART;
import static org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS;

@Slf4j
public abstract class Test2SqlStrategyCommon extends SummaryStrategyCommon {

    public static final String REFLECT_PROMPT = """
            你是一个MySQL专家，具备强大的SQL纠错能力与SQL优化能力，你能依据标准的MySQL8.0语法规范来纠正或优化用户给出的SQL，请遵循以下要求：
                        
            - 你只需优化SQL语法保证起能够正常执行，不要修改原SQL语句意图
            - 如果要查询的每个英文字段后使用 `AS` 定义了文别名，你需要确保反引号（`）包围别名
            - 你只需回答优化后的干净的SQL语句，不需要解释，不需要回答除SQL语句外的信息
            - 如果出现额外的markdown字符如: ```或```sql时请删除后再回答
            
            请基于以上指导原则，优化以下提供的SQL，提供相应优化后可执行的SQL查询语句
                    
            需要优化的SQL：
            {sql}
            """;

    public static final String QUESTION_REWRITE_PROMPT = """
            你是一个自然语言优化的专家，你擅长将用户的非专业的口语化指令要求优化为数据库查询领域内专业的术语指令要求，
            以便MySQL专家能够更好的理解用户的查询指令，请遵循以下要求：
            - 优化时可参考给出的查询指令示例
            - 优化后的指令也只能是自然语言，而不能是SQL语句或者包含SQL语句
            - 优化后的指令尽量简练，不要篡改原指令语义
            - 你只需回答优化后的指令，不需要解释，不需要出现除了指令内容以外的字样
            请基于以上指导原则，并遵照查询指令示例，提供相应优化后的查询指令

            ## 查询指令示例
            {example}
            ## 需要优化的查询指令
            {question}
                        
            """;


    public Test2SqlStrategyCommon(ChatClient chatClient, VectorStore vectorStore, OllamaChatProperties properties, AiMessageChatMemory chatMemory) {
        super(chatClient, vectorStore, properties, chatMemory);
    }

    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageContext context) {
        log.info("text2sql模式 streamChat => app: {} => konwledgeId: {}", context.getApp().getName(), context.getKnowledgeIds());

        List<Document> documents =
                vectorStore.similaritySearch(buildSearchRequest(context));

        String example = getExamples(documents);

        // 问题优化
        String question = rewriteSqlQuestion(context.getQuestion(), example);
        log.info("优化后问题：{}", question);
        context.setOptimizedQuestion(question);


        OllamaOptions options = properties.getOptions();
        options.withTemperature(context.getApp().getModelSetting().getTemperature());

        ChatClient.ChatClientRequest chatRequest = getChatRequest(context);


        // 生成初步SQL
        ChatResponse chatResponse = chatRequest.options(options)
                .advisors(advisor -> {
                    // 问答能力
                    advisor.advisors(new Text2SqlAdvisor(vectorStore, buildSearchRequest(context), TEXT2SQL_PART));
                }).call().chatResponse();

        String initSql = chatResponse.getResult().getOutput().getContent();

        String sqlExample = (String) chatResponse.getMetadata().get("example");

        String schema = (String) chatResponse.getMetadata().get("schema");

        PromptTemplate promptTemplate = new PromptTemplate(REFLECT_PROMPT, Map.of("sql", initSql
        ));

        // 生成最终SQL


        // 执行SQL

//        SQLExecutor.execute();

        // 绘制图表


        // 调用大模型生成回答
        return baseStreamResponse(chatClient.prompt()
                .user(user -> {
                    user.text(promptTemplate.create().getContents());
                }).options(options)
                .advisors(advisor -> {
                    advisor.params(Map.of(RETRIEVED_DOCUMENTS, chatResponse.getMetadata().get(RETRIEVED_DOCUMENTS)));
                    setBaseAdvisor(advisor, context);
                }), context);
    }









    public static String getExamples(List<Document> documents) {

        StringBuilder sqlExampleBuilder = new StringBuilder();

        for (Document document : documents) {
            Map<String, Object> metadata = document.getMetadata();

            String title = (String) metadata.get(DocMetaData.METADATA_TITLE);

            if (title != null && title.contains("查询")) {
                sqlExampleBuilder.append(getContent(document));
                sqlExampleBuilder.append(System.lineSeparator());

            }
        }
        return sqlExampleBuilder.toString();
    }

    private String rewriteSqlQuestion(String question, String example) {
        Map<String, Object> variables = Map.of("question", question,
                "example", example);
        PromptTemplate promptTemplate = new PromptTemplate(QUESTION_REWRITE_PROMPT, variables);
        return chatClient.prompt().user(promptTemplate.create().getContents()).call().content();
    }

    public static String getContent(Document doc) {
        String type = (String) doc.getMetadata().get(DocMetaData.METADATA_TYPE);
        if (SplitType.DEFAULT_QA.getDocType().equals(type)) {
            String content = (String) doc.getMetadata().get(DocMetaData.METADATA_CONTENT);
            String[] split = content.split(System.lineSeparator());
            for (String s : split) {
                if (s.contains("查询")) return s;
            }
        }
        return doc.getContent();
    }


}
