package com.letfate.aidiviner.diviner.ai;

import lombok.Getter;

/**
 * @author Coaixy
 * @createTime 2025-01-23
 * @packageName fun.diviner.diviner.Ai
 **/


@Getter
public enum AIModel {
    DEEPSEEK_REPONSER(
            "deepseek-reasoner",
            "https://api.deepseek.com",
            "sk-69bb4ae0584e48c184091c8092bde296"
    ),
    GLM_FLASH(
            "glm-4-flash",
            "https://open.bigmodel.cn/api/paas/v4/",
            "4d9beaa5e55e49d08436e647d82b6fc9.EZwIc35RcQWLcAcB"
    );

    private final String modelName;
    private final String baseApi;
    private final String key;

    AIModel(String modelName, String baseApi, String key) {
        this.modelName = modelName;
        this.baseApi = baseApi;
        this.key = key;
    }

}