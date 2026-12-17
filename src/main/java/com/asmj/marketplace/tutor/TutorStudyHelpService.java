package com.asmj.marketplace.tutor;

import com.asmj.marketplace.ai.GeminiAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Parent-authorised AI study help. Requests are stateless; no question/image history is persisted. */
@Service
public class TutorStudyHelpService {
    private static final Logger log = LoggerFactory.getLogger(TutorStudyHelpService.class);
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private final GeminiAiProperties properties;
    private final ObjectMapper mapper;
    private final RestClient client;

    public TutorStudyHelpService(GeminiAiProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
        this.client = RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    public String answer(TutorStudentProfile learner, String subject, String question) {
        return answer(learner, subject, question, null, null);
    }

    public String answer(TutorStudentProfile learner, String subject, String question, byte[] image, String mimeType) {
        return answer(learner, subject, question, image, mimeType, "");
    }

    public String answer(TutorStudentProfile learner, String subject, String question, byte[] image, String mimeType, String priorContext) {
        validate(learner, subject, question, image);
        if (image != null) validateImage(image, mimeType);
        ensureConfigured();

        String grade = safe(learner.getGrade(), 40);
        String ageBand = safe(learner.getAgeBand(), 20);
        String prompt = "You are ASMJ Tutor Connect's friendly, child-safe school tutor. " +
            "Answer the learner's current question directly, naturally and clearly. " +
            "DEFAULT STYLE: write a normal human answer in simple, age-appropriate language, using one or two short paragraphs. " +
            "Do not announce a lesson structure. Do not write labels such as Step 1, Step 2, What we need to find, Final Answer, Try it, or Key idea unless the learner explicitly asks for that format. " +
            "Do not add headings, Markdown symbols, hashtags, asterisks, decorative characters, emojis, formula delimiters or unnecessary introductory phrases. " +
            "Do not turn a simple question into a lesson, worksheet, quiz, exercise or long explanation. Give the answer first. Add only the brief explanation needed to make it understandable. " +
            "If the learner asks for a story, poem, letter, essay, paragraph or other writing task, create that requested content directly in the requested form. " +
            "If the learner asks for examples, give clear examples. If the learner asks for a table or list, use that format. Only use numbered steps when the learner specifically requests step-by-step instructions or when a multi-stage solution genuinely cannot be explained clearly otherwise. " +
            "For simple arithmetic, show the calculation and answer directly, for example: 10 × 5 = 50. Explain briefly only if helpful or requested. " +
            "Match the requested length: a short question normally needs a short answer. Do not append an unsolicited practice question or quiz. " +
            "Use ordinary punctuation and school-friendly symbols. Do not use LaTeX, TeX commands or dollar-sign math delimiters. " +
            "Never refuse harmless schoolwork or replace the requested task with a different activity. If an image is attached, read it carefully and mention only if something is unclear. " +
            "If a request is unsafe, respond safely and briefly. Never collect personal information, shame or frighten the learner. " +
            "Learner grade: " + grade + "; age band: " + ageBand + "; subject: " + safe(subject, 60) + ".\\n" +
            "Recent conversation (for continuity only):\\n" + safe(priorContext, 9000) + "\\n" +
            "Current learner question (answer this directly):\\n" +
            (StringUtils.hasText(question) ? question.trim() : "Please answer the question shown in the attached image.");
        try {
            var parts = mapper.createArrayNode();
            parts.addObject().put("text", prompt);
            if (image != null) {
                var inline = parts.addObject().putObject("inline_data");
                inline.put("mime_type", mimeType);
                inline.put("data", Base64.getEncoder().encodeToString(image));
            }
            var body = mapper.createObjectNode();
            body.putArray("contents").addObject().set("parts", parts);
            body.putObject("generationConfig").put("temperature", 0.2).put("maxOutputTokens", 700);
            String raw = client.post()
                .uri("/models/{model}:generateContent?key={key}", properties.getModel(), properties.getApiKey())
                .body(body).retrieve().body(String.class);
            JsonNode response = mapper.readTree(raw);
            StringBuilder answerText = new StringBuilder();
            for (JsonNode part : response.path("candidates").path(0).path("content").path("parts")) {
                String textPart = part.path("text").asText("");
                if (StringUtils.hasText(textPart)) {
                    if (answerText.length() > 0) answerText.append("\n");
                    answerText.append(textPart.trim());
                }
            }
            String result = answerText.toString().trim();
            // Convert common TeX math wrappers to plain school-friendly notation.
            result = normalizeLearnerAnswer(result);
            result = normalizeTutorFormatting(result);
            if (!StringUtils.hasText(result)) {
                String reason = response.path("promptFeedback").path("blockReason").asText("");
                if (StringUtils.hasText(reason)) throw new IllegalStateException("This question or image could not be processed safely. Please try a different learning question.");
                throw new IllegalStateException("The AI returned an empty answer. Please try again with a shorter question or clearer image.");
            }
            return result.length() > 7000 ? result.substring(0, 7000) : result;
        } catch (RestClientResponseException ex) {
            int status = ex.getStatusCode().value();
            log.error("Gemini Study Help request failed: HTTP {}. Response: {}", status, safeErrorBody(ex.getResponseBodyAsString()));
            throw new IllegalStateException(userMessage(status, ex.getStatusCode()));
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Gemini Study Help request failed: {}", ex.getClass().getSimpleName());
            throw new IllegalStateException("Study Help could not complete the AI request. Please try again shortly.");
        }
    }

    /**
     * Gemini occasionally emits section markers inline despite the formatting instructions.
     * Split known tutor sections before saving so both current and reopened chats remain readable.
     */
    private String normalizeTutorFormatting(String value) {
        if (value == null) return "";
        String result = value.replace("\r\n", "\n").replace('\r', '\n');
        result = result.replaceAll("(?i)\\s+(?=(?:What we need to find|Key idea|Remember|Examples?|Step\\s*\\d+|Final Answer|Try it|Practice question|Quick check)\\s*:)", "\n");
        result = result.replaceAll("(?i)\\s+(?=\\*\\*(?:What we need to find|Key idea|Remember|Examples?|Step\\s*\\d+|Final Answer|Try it|Practice question|Quick check)\\*\\*)", "\n");
        result = result.replaceAll("(?<!^)[ \\t]+(?=###\\s)", "\n");
        result = result.replaceAll("[ \\t]+\\n", "\n").replaceAll("\\n{3,}", "\n\n").trim();
        return result;
    }

    private String normalizeLearnerAnswer(String value) {
        if (value == null) return "";
        String result = value.replace("\r\n", "\n").replace('\r', '\n').trim();

        // Remove TeX environment wrappers and their optional nested array alignment spec.
        result = result.replaceAll("(?s)\\\\begin\\{(?:array|aligned|cases|matrix)\\}", "")
                       .replaceAll("(?s)\\\\end\\{(?:array|aligned|cases|matrix)\\}", "")
                       .replaceAll("\\{[^{}]*\\{[^{}]*\\}[^{}]*\\}", "");

        // Remove math delimiters while preserving the expression itself.
        result = result.replaceAll("(?s)\\\\\\[(.*?)\\\\\\]", "$1")
                       .replaceAll("(?s)\\\\\\((.*?)\\\\\\)", "$1")
                       .replaceAll("(?s)\\$\\$(.*?)\\$\\$", "$1")
                       .replaceAll("(?s)(?<!\\\\)\\$(?!\\s)([^$]+?)\\$", "$1");

        result = result.replace("\\times", " × ")
                       .replace("\\cdot", " · ")
                       .replace("\\div", " ÷ ")
                       .replace("\\leq", " ≤ ")
                       .replace("\\geq", " ≥ ")
                       .replace("\\neq", " ≠ ")
                       .replace("\\quad", " ")
                       .replace("\\qquad", " ")
                       .replace("\\hline", "")
                       .replace("\\\\hline", "")
                       .replace("\\,", " ")
                       .replace("\\;", " ")
                       .replace("\\!", "")
                       .replaceAll("\\\\text\\{([^{}]*)\\}", "$1")
                       .replaceAll("\\\\boxed\\{([^{}]*)\\}", "$1")
                       .replaceAll("\\\\(?:left|right)", "")
                       .replaceAll("\\\\\\\\", "\n")
                       .replaceAll("(?m)^\\s*&\\s*", "")
                       .replaceAll("(?m)\\s*&\\s*", " ")
                       .replace("$", "")
                       .replaceAll("[ \\t]{2,}", " ")
                       .replaceAll("[ \\t]+\\n", "\n")
                       .replaceAll("\\\\+$", "")
                       .replaceAll("(?m)\\\\+\\s*$", "")
                       .replaceAll("\\n{3,}", "\n\n")
                       .trim();
        return result;
    }

    private void validate(TutorStudentProfile learner, String subject, String question, byte[] image) {
        if (learner == null) throw new IllegalArgumentException("Select a learner profile.");
        if (!StringUtils.hasText(subject) || subject.length() > 60) throw new IllegalArgumentException("Choose a subject.");
        if (image == null && (!StringUtils.hasText(question) || question.trim().length() < 3))
            throw new IllegalArgumentException("Type a question or attach an image of your question.");
        if (StringUtils.hasText(question) && question.trim().length() > 1200)
            throw new IllegalArgumentException("Keep your question within 1,200 characters.");
    }

    private void validateImage(byte[] image, String mimeType) {
        if (image.length == 0 || image.length > MAX_IMAGE_BYTES) throw new IllegalArgumentException("Choose an image smaller than 5 MB.");
        if (!StringUtils.hasText(mimeType) || !(mimeType.equalsIgnoreCase("image/jpeg") || mimeType.equalsIgnoreCase("image/png") || mimeType.equalsIgnoreCase("image/webp")))
            throw new IllegalArgumentException("Please upload a JPG, PNG or WebP image.");
    }

    private void ensureConfigured() {
        if (!properties.isEnabled() || !StringUtils.hasText(properties.getApiKey()))
            throw new IllegalStateException("AI Study Help is not configured. Please contact the site administrator.");
        if (!StringUtils.hasText(properties.getModel())) throw new IllegalStateException("The AI model is not configured. Please contact the site administrator.");
    }

    private String userMessage(int status, HttpStatusCode ignored) {
        if (status == 400 || status == 404) return "The configured Gemini model or request is unavailable. Please ask the site administrator to update the Gemini model setting (recommended: gemini-3.5-flash-lite).";
        if (status == 401 || status == 403) return "Gemini authentication failed. Please ask the site administrator to verify the API key and API access.";
        if (status == 429) return "The AI service is temporarily busy or its usage limit has been reached. Please try again later.";
        if (status >= 500) return "The Gemini AI service is temporarily unavailable. Please try again shortly.";
        return "Study Help received an error from the AI service (HTTP " + status + "). Please try again later.";
    }

    private String safeErrorBody(String body) {
        if (body == null) return "(empty response)";
        String cleaned = body.replaceAll("(?i)(key|api[_-]?key)\\s*[:=]\\s*[^,\\s}]+", "$1=[redacted]").replaceAll("[\\r\\n]", " ");
        return cleaned.substring(0, Math.min(cleaned.length(), 900));
    }

    private String safe(String value, int max) {
        if (value == null) return "Not specified";
        String cleaned = value.replaceAll("[\\r\\n]", " ").trim();
        return cleaned.substring(0, Math.min(cleaned.length(), max));
    }
}
