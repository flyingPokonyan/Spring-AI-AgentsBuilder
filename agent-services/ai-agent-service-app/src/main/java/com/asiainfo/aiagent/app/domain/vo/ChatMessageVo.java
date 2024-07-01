package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ChatMessageVo {


    private String content;

    private StoreDocVo doc;

    private List<Long> segIdList;

    private String id;
}
