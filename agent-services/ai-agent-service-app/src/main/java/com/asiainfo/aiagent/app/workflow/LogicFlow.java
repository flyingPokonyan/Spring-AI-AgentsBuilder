package com.asiainfo.aiagent.app.workflow;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogicFlow {
    List<LfNode> nodes;

    List<LfEdge> edges;


}
