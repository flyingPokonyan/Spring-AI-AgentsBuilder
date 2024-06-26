package com.asiainfo.aiagent.app.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WebsocketMessageDTO implements Serializable {

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 类型
     */
    private String type;

    /**
     * 数据
     */
    private Object data;

}
