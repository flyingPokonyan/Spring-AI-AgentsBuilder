package com.asiainfo.llm.sdk.asiainfocloud;


import com.asiainfo.llm.sdk.asiainfocloud.api.AsiainfoCloudAiApi;
import com.asiainfo.llm.sdk.asiainfocloud.param.Choices;
import com.asiainfo.llm.sdk.asiainfocloud.param.GenerationParam;
import com.asiainfo.llm.sdk.asiainfocloud.param.GenerationResponse;
import com.asiainfo.llm.sdk.asiainfocloud.param.Message;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.ModelOptionsUtils;
import org.springframework.ai.model.function.AbstractFunctionCallSupport;
import org.springframework.ai.model.function.FunctionCallbackContext;
import org.springframework.ai.model.function.FunctionCallingOptions;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;

@Slf4j
public class AsiainfoCloudAiChatModel extends AbstractFunctionCallSupport<Message, GenerationParam, GenerationResponse> implements ChatModel {
    private final AsiainfoCloudAiApi asiainfoCloudAiApi;
    private final AsiainfoCloudAiChatOptions defaultOptions;

    public AsiainfoCloudAiChatModel(AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiChatOptions defaultOptions) {
        this(null, asiainfoCloudAiApi, defaultOptions);
    }

    public AsiainfoCloudAiChatModel(FunctionCallbackContext functionCallbackContext, AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiChatOptions defaultOptions) {
        super(functionCallbackContext);
        this.asiainfoCloudAiApi = asiainfoCloudAiApi;
        this.defaultOptions = defaultOptions;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        return toResponse(callWithFunctionSupport(toParam(prompt)));
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return AsiainfoCloudAiChatOptions.fromOptions(defaultOptions);
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        GenerationParam params = toParam(prompt);
        Flux<GenerationResponse> response = asiainfoCloudAiApi.chatCompletionStream(params);

//        return response.map(chunk -> {
//            Generation generation = (chunk.getChoices().get(0) != null) ? new Generation(chunk.getChoices().get(0).getMessage().getContent())
//                    : new Generation("");
//            if (Boolean.TRUE.equals(chunk.done())) {
//                generation = generation.withGenerationMetadata(ChatGenerationMetadata.from("unknown", null));
//            }
//            return new ChatResponse(List.of(generation), OllamaChatResponseMetadata.from(chunk));
//        });

        return response
                .switchMap(generationResult -> handleFunctionCallOrReturnStream(params, Flux.just(generationResult)))
                .map(this::toResponse);
    }


    public GenerationParam toParam(Prompt prompt) {
        List<Message> list = prompt.getInstructions()
                .stream()
                .map(instruction -> {
                    Message message = Message.builder()
                            .role(instruction.getMessageType().getValue())
                            .content(instruction.getContent())
                            .build();
                    return message;
                })
                .toList();

        GenerationParam.GenerationParamBuilder builder = GenerationParam.builder();
        builder
                .messages(list.get(0).getContent())
//                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
        ;
        AsiainfoCloudAiChatOptions options = new AsiainfoCloudAiChatOptions();
        if (defaultOptions != null) {
            options = ModelOptionsUtils.merge(defaultOptions, options, AsiainfoCloudAiChatOptions.class);
            Set<String> enabledFunctions = handleFunctionCallbackConfigurations(defaultOptions, false);
            options.setFunctions(enabledFunctions);
        }
        if (prompt.getOptions() != null) {
            if (!(prompt.getOptions() instanceof AsiainfoCloudAiChatOptions)) {
                throw new IllegalArgumentException("AsiainfoCloudAiChatOptions is required");
            }
            options = ModelOptionsUtils.merge(prompt.getOptions(), options, AsiainfoCloudAiChatOptions.class);
            Set<String> enabledFunctions = handleFunctionCallbackConfigurations((FunctionCallingOptions) prompt.getOptions(), true);
            options.setFunctions(enabledFunctions);
        }
//        if (!CollectionUtils.isEmpty(options.getFunctions())) {
//            builder.tools(getFunctionTools(options.getFunctions()));
//        }
        if (StringUtils.hasText(options.getModel())) {
            builder.model(options.getModel());
        }
        if (options.getMaxTokens() != null) {
            builder.maxTokens(options.getMaxTokens());
        }
        if (options.getTopP() != null) {
            builder.topP(options.getTopP().intValue());
        }
        if (options.getTopK() != null){
            builder.topK(options.getTopK());
        }
        if (options.getTemperature() != null) {
            builder.temperature(options.getTemperature());
        }
        if (options.getN() != null){
            builder.n(options.getN());
        }
        return builder.build();
    }

//    private List<ToolBase> getFunctionTools(Set<String> functionNames) {
//        return this.resolveFunctionCallbacks(functionNames).stream().map(functionCallback -> {
//            FunctionDefinition functionDefinition = FunctionDefinition.builder()
//                    .name(functionCallback.getName())
//                    .description(functionCallback.getDescription())
//                    .parameters(JsonParser.parseString(functionCallback.getInputTypeSchema()).getAsJsonObject()).build();
//            functionDefinition.getParameters().remove("$schema");
//            functionDefinition.getParameters().remove("description");
//            ToolBase function = ToolFunction.builder().type("function")
//                    .function(functionDefinition).build();
//            return function;
//        }).toList();
//    }

    public ChatResponse toResponse(GenerationResponse result) {
        List<Generation> generations = result
                .getChoices()
                .stream()
                .map(choice -> new Generation(choice.getMessage().getContent())
                        .withGenerationMetadata(ChatGenerationMetadata.from(choice.getFinishReason(), null)))
                .toList();

        ChatResponseMetadata chatResponseMetadata = new ChatResponseMetadata.DefaultChatResponseMetadata() {
            @Override
            public Usage getUsage() {
                return new Usage() {
                    @Override
                    public Long getPromptTokens() {
                        return result.getUsage().getPromptTokens();
                    }

                    @Override
                    public Long getGenerationTokens() {
                        return result.getUsage().getCompletionTokens();
                    }
                };
            }
        };
        return new ChatResponse(generations, chatResponseMetadata);
    }

    @Override
    protected GenerationParam doCreateToolResponseRequest(GenerationParam previousRequest, Message responseMessage, List<Message> conversationHistory) {
//        for (ToolCallBase toolCall : responseMessage.getToolCalls()) {
//            if (toolCall instanceof ToolCallFunction toolCallFunction) {
//                String functionName = toolCallFunction.getFunction().getName();
//                String functionArguments = toolCallFunction.getFunction().getArguments();
//                if (!this.functionCallbackRegister.containsKey(functionName)) {
//                    throw new RuntimeException("No function callback found for function name: " + functionName);
//                }
//                String functionResponse = this.functionCallbackRegister.get(functionName).call(functionArguments);
//                conversationHistory.add(Message.builder().role("tool").content(functionResponse)
//                        .toolCallId(toolCall.getId()).build());
//            }
//        }
//        previousRequest.setMessages(conversationHistory);
        return previousRequest;
    }

    @Override
    protected List<Message> doGetUserMessages(GenerationParam request) {
        return List.of(new Message("user",request.getMessages()));
    }

    @Override
    protected Message doGetToolResponseMessage(GenerationResponse response) {
        return response.getChoices().get(0).getMessage();
    }

    @Override
    protected GenerationResponse doChatCompletion(GenerationParam request) {
        return asiainfoCloudAiApi.chatCompletion(request);
    }

    @Override
    protected Flux<GenerationResponse> doChatCompletionStream(GenerationParam request) {
        return this.asiainfoCloudAiApi.chatCompletionStream(request);
    }

    @Override
    protected boolean isToolFunctionCall(GenerationResponse response) {
        if (response == null) {
            return false;
        }
        if (CollectionUtils.isEmpty(response.getChoices())) {
            return false;
        }
        Choices choices = response.getChoices().get(0);
//        return !CollectionUtils.isEmpty(choices.getMessage().getToolCalls());
        return false;
    }
}
