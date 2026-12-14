package com.asmj.marketplace.resume;

import com.asmj.marketplace.ai.GeminiAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ResumeAiService {
    private final GeminiAiProperties properties;
    private final ObjectMapper mapper;
    private final RestClient client;
    public ResumeAiService(GeminiAiProperties properties, ObjectMapper mapper) {
        this.properties=properties; this.mapper=mapper;
        this.client=RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }
    public String improve(String section, String source) {
        if (source == null || source.isBlank()) throw new IllegalArgumentException("Enter some details before asking Gemini to improve this section.");
        if (source.length() > 5000) throw new IllegalArgumentException("Please keep this section under 5,000 characters.");
        if (!properties.isEnabled() || properties.getApiKey()==null || properties.getApiKey().isBlank())
            throw new IllegalStateException("Gemini AI is not configured. Please try again later.");
        String instruction = switch(section == null ? "" : section.toLowerCase()) {
            case "summary" -> "Rewrite this career summary professionally in first person, concise and factual.";
            case "experience" -> "Improve the wording of this work experience while preserving only the facts supplied.";
            case "skills" -> "Organise these stated skills into a clear, readable resume skills section. Do not add skills.";
            case "projects" -> "Improve the description of these projects while preserving the facts and technologies supplied.";
            case "headline" -> "Create a concise professional headline using only the supplied facts.";
            default -> throw new IllegalArgumentException("This resume section cannot be enhanced by AI.");
        };
        String prompt = "You are a resume writing assistant. " + instruction + " Never invent qualifications, employers, dates, achievements, metrics, certifications or skills. Return only the improved text. User-provided content:\n" + source;
        try {
            var body=mapper.createObjectNode(); var contents=body.putArray("contents");
            contents.addObject().putArray("parts").addObject().put("text",prompt);
            body.putObject("generationConfig").put("temperature",0.2);
            String raw=client.post().uri("/models/{model}:generateContent?key={key}",properties.getModel(),properties.getApiKey())
                .body(body).retrieve().body(String.class);
            JsonNode response=mapper.readTree(raw);
            String result=response.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("").trim();
            if(result.isBlank()) throw new IllegalStateException("Gemini did not return improved text. Please try again.");
            return result.length()>6000 ? result.substring(0,6000) : result;
        } catch (IllegalArgumentException | IllegalStateException ex) { throw ex; }
        catch (Exception ex) { throw new IllegalStateException("Unable to contact Gemini right now. Your original text has been preserved."); }
    }
}
