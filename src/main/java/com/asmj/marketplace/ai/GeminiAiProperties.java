package com.asmj.marketplace.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai.gemini")
public class GeminiAiProperties {
    private boolean enabled = false;
    private String apiKey = "";
    private String model = "gemini-3.5-flash-lite";
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";
    private int maxResults = 12;
    private int maxPromptChars = 1200;
    public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
    public String getApiKey(){return apiKey;} public void setApiKey(String v){apiKey=v;}
    public String getModel(){return model;} public void setModel(String v){model=v;}
    public String getBaseUrl(){return baseUrl;} public void setBaseUrl(String v){baseUrl=v;}
    public int getMaxResults(){return maxResults;} public void setMaxResults(int v){maxResults=v;}
    public int getMaxPromptChars(){return maxPromptChars;} public void setMaxPromptChars(int v){maxPromptChars=v;}
}
