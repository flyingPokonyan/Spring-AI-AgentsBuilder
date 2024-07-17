package com.asiainfo.aiagent.app.advisor;

import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class SummaryAdvisor  extends QuestionAnswerAdvisor {

    private static final String DEFAULT_USER_TEXT_ADVISE = """
			Context information is below.
			---------------------
			{question_answer_context}
			---------------------
			Given the context and provided history information and not prior knowledge,
			reply to the user comment. If the answer is not in the context, inform
			the user that you can't answer the question.
			""";

    private final VectorStore vectorStore;

    private final SearchRequest searchRequest;

    private final String userTextAdvise;

    public SummaryAdvisor(VectorStore vectorStore, SearchRequest searchRequest) {
        this(vectorStore,searchRequest,DEFAULT_USER_TEXT_ADVISE);
    }

    public SummaryAdvisor(VectorStore vectorStore, SearchRequest searchRequest, String userTextAdvise) {
        super(vectorStore, searchRequest, userTextAdvise);
        this.vectorStore = vectorStore;
        this.searchRequest = searchRequest;
        this.userTextAdvise = userTextAdvise;
    }


    @Override
    public AdvisedRequest adviseRequest(AdvisedRequest request, Map<String, Object> context) {

        // 1. Advise the system text.
        String advisedUserText = request.userText() + System.lineSeparator() + this.userTextAdvise;

        // 2. Search for similar documents in the vector store.
        List<Document> documents = vectorStore.similaritySearch(searchRequest);

        if (CollectionUtils.isEmpty(documents)){
            log.warn("未命中文档");
        }

        log.info("命中：{}篇文档",documents.size());

        context.put(RETRIEVED_DOCUMENTS, documents);


        // todo rerank

        // todo 反思，优化答案
        // 3. Create the context from the documents.
        String documentContext = documents.stream()
                .map(doc-> (String) doc.getContent())
                .collect(Collectors.joining(System.lineSeparator()));

        // 4. Advise the user parameters.
        Map<String, Object> advisedUserParams = new HashMap<>(request.userParams());
        advisedUserParams.put("question_answer_context", documentContext);

        AdvisedRequest advisedRequest = AdvisedRequest.from(request)
                .withUserText(advisedUserText)
                .withUserParams(advisedUserParams)
                .build();

        return advisedRequest;
    }
}
