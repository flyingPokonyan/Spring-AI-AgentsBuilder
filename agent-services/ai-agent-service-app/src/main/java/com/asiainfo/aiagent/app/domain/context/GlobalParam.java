package com.asiainfo.aiagent.app.domain.context;

import com.asiainfo.aiagent.app.workflow.LfNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class GlobalParam {

    private String question;

    private List<LfNode> nodes;

}
