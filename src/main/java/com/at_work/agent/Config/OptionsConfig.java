package com.at_work.agent.Config; // 注意包名规范：小写 config

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "my.api") // 对应配置前缀 my.api
public class OptionsConfig {

    private String model;
    private String apiKey;
    private String maxToken;
    private String top;
}