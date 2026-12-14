package com.asmj.marketplace.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GeminiQueryInterpreter {
    private final GeminiAiProperties properties;
    private final ObjectMapper mapper;
    private final RestClient client;
    public GeminiQueryInterpreter(GeminiAiProperties properties, ObjectMapper mapper) {
        this.properties=properties; this.mapper=mapper; this.client=RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }
    public SearchIntent interpret(String input) {
        if(properties.isEnabled() && properties.getApiKey()!=null && !properties.getApiKey().isBlank()) {
            try { return interpretWithGemini(input); } catch(Exception ignored) { /* Safe local-search fallback; never query an external catalogue. */ }
        }
        return fallback(input);
    }
    private SearchIntent interpretWithGemini(String input) throws Exception {
        String prompt = "Convert this customer request into JSON only with keys keywords, minPrice, maxPrice, category. " +
            "keywords must be concise marketplace product search terms; prices numeric or null; category a short category hint or null. " +
            "Do not recommend or invent products. Request: " + input.substring(0, Math.min(input.length(), properties.getMaxPromptChars()));
        var body = mapper.createObjectNode();
        var contents=body.putArray("contents"); var content=contents.addObject(); var parts=content.putArray("parts"); parts.addObject().put("text",prompt);
        var generation=body.putObject("generationConfig"); generation.put("temperature",0.1); generation.put("responseMimeType","application/json");
        String raw=client.post().uri("/models/{model}:generateContent?key={key}",properties.getModel(),properties.getApiKey()).body(body).retrieve().body(String.class);
        JsonNode response=mapper.readTree(raw); String text=response.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        JsonNode parsed=mapper.readTree(text);
        return new SearchIntent(clean(parsed.path("keywords").asText("")), decimal(parsed.get("minPrice")), decimal(parsed.get("maxPrice")), clean(parsed.path("category").asText("")), true);
    }
    private SearchIntent fallback(String input) {
        String normalized=input==null?"":input.trim(); Matcher m=Pattern.compile("(?i)(?:under|below|less than|upto|up to)\\s*₹?\\s*([0-9,]+(?:\\.[0-9]{1,2})?)").matcher(normalized);
        BigDecimal max=null; if(m.find()) try {max=new BigDecimal(m.group(1).replace(",",""));}catch(Exception ignored){}
        String keywords=normalized.replaceAll("(?i)(under|below|less than|upto|up to)\\s*₹?\\s*[0-9,]+(?:\\.[0-9]{1,2})?", " ").replaceAll("(?i)\\b(show me|find|search|looking for|please|want|need)\\b", " ").replaceAll("[^\\p{L}\\p{N} ]"," ").replaceAll("\\s+"," ").trim();
        return new SearchIntent(keywords,null,max,"",false);
    }
    private String clean(String s){return s==null?"":s.trim().substring(0,Math.min(s.trim().length(),120));}
    private BigDecimal decimal(JsonNode n){if(n==null||n.isNull()||!n.isNumber())return null;return n.decimalValue().max(BigDecimal.ZERO);}
    public record SearchIntent(String keywords, BigDecimal minPrice, BigDecimal maxPrice, String category, boolean aiAssisted) {}
}
