package com.asmj.marketplace.ai;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GeminiAiProperties.class)
public class AiConfiguration {}
