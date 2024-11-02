package com.agents.builder.main.controller;


import com.agents.builder.common.ai.enums.ModelType;
import com.agents.builder.common.core.domain.R;
import com.agents.builder.common.ai.enums.LlmProvider;
import com.agents.builder.main.domain.bo.ModelBo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/provider")
@RequiredArgsConstructor
public class ProviderController {

    @GetMapping
    public R<?> getProviderList(){
        return R.ok(LlmProvider.getAllProvider());
    }

    @GetMapping("/model_type_list")
    public R<?> getModelTypeList(ModelBo bo) {
        return R.ok(ModelType.getAllType());
    }
}
