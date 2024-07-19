/**
  * Copyright 2024 json.cn
  */
package com.asiainfo.llm.sdk.asiainfocloud.param;
import lombok.Data;

import java.util.List;

/**
 * Auto-generated: 2024-07-18 21:5:31
 *
 * @author json.cn (i@json.cn)
 * @website http://www.json.cn/
 */
@Data
public class GenerationResponse {

    private String id;
    private String object;
    private long created;
    private String model;
    private List<Choices> choices;
    private Usage usage;

}
