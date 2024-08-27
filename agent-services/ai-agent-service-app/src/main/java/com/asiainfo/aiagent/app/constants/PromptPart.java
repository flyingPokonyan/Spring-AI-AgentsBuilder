package com.asiainfo.aiagent.app.constants;

public class PromptPart {


    public static final String QUESTION = "{question}";

    public static final String EXAMPLE = "{example}";

    public static final String SCHEMA = "{schema}";

    public static final String TEXT2SQL_PART = """
            查询示例：
            ---
            {example}
            ---
            
            相关的表结构信息：
            ---
            {question_answer_context}
            ---
            """;

    public static final String DOC_PART = """
            使用以下文档回答问题
            文档：
            ---
            {question_answer_context}
            ---
            """;

    public static final String Q_PART = """
            问题：
            ---
            {question}
            ---
            """;
}
