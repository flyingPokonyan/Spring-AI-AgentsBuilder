package com.asiainfo.aiagent.app.workflow;

import com.asiainfo.aiagent.app.enums.ChainStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class ChainResult {

    protected List<ChainNode> nodeContext;

    protected Map<String,Object> globalData;

    protected ChainStatus status;

    protected Flux<String> answer;
}
