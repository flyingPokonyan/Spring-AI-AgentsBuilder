package com.asiainfo.aiagent.app.constants;

public class PromptPart {


    public static final String QUESTION = "{question}";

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
