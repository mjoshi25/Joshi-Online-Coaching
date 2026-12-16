package com.asmj.marketplace.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
            try { return interpretWithGemini(input); } catch(Exception ignored) { /* Local fallback still searches only ASMJ Shoppe. */ }
        }
        return fallback(input);
    }
    private SearchIntent interpretWithGemini(String input) throws Exception {
        String prompt = "Extract a structured search request as JSON only. Keys: module (PRODUCT or RENTAL), keywords, minPrice, maxPrice, category, seats, pickupDate, returnDate, location. " +
             "Use module RENTAL for requests to rent/hire/lease cars, bikes, taxis, vans, buses or vehicles; also classify generic requests such as need a vehicle or looking for transport as RENTAL. " +
            "Prices are numeric INR amounts or null. seats is an integer or null. Dates must be ISO yyyy-MM-dd or null; never guess a year/date. " +
            "location is a city/area explicitly mentioned or null. keywords must contain only item/vehicle type and descriptive terms, not dates, location, booking words or budget. " +
            "Do not invent listings or claim availability. Request: " + input.substring(0, Math.min(input.length(), properties.getMaxPromptChars()));
        var body=mapper.createObjectNode(); var contents=body.putArray("contents"); var content=contents.addObject(); content.putArray("parts").addObject().put("text",prompt);
        var generation=body.putObject("generationConfig"); generation.put("temperature",0.1); generation.put("responseMimeType","application/json");
        String raw=client.post().uri("/models/{model}:generateContent?key={key}",properties.getModel(),properties.getApiKey()).body(body).retrieve().body(String.class);
        JsonNode response=mapper.readTree(raw); String text=response.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        JsonNode parsed=mapper.readTree(text);
        return new SearchIntent(clean(parsed.path("module").asText("")),clean(parsed.path("keywords").asText("")),decimal(parsed.get("minPrice")),decimal(parsed.get("maxPrice")),clean(parsed.path("category").asText("")),integer(parsed.get("seats")),date(parsed.path("pickupDate").asText("")),date(parsed.path("returnDate").asText("")),clean(parsed.path("location").asText("")),true);
    }
    private SearchIntent fallback(String input) {
        String raw=input==null?"":input.trim();
        Matcher price=Pattern.compile("(?i)(?:under|below|less than|upto|up to|budget(?: of)?|within)\\s*₹?\\s*([0-9,]+(?:\\.[0-9]{1,2})?)").matcher(raw);
        BigDecimal max=null; if(price.find()) try {max=new BigDecimal(price.group(1).replace(",",""));}catch(Exception ignored){}
        Matcher seats=Pattern.compile("(?i)(\\d{1,2})\\s*[- ]?seater|(?:for|upto|up to)\\s*(\\d{1,2})\\s*(?:people|passengers|persons)").matcher(raw);
        Integer seatCount=null; if(seats.find()) try {seatCount=Integer.valueOf(seats.group(1)!=null?seats.group(1):seats.group(2));}catch(Exception ignored){}
        Matcher location=Pattern.compile("(?i)\\b(?:in|near|around|to)\\s+(?!travel\\b|travelling\\b|traveling\\b|go\\b|going\\b)([A-Za-z][A-Za-z .'-]{1,45}?)(?=\\s+(?:for|under|below|from|on|starting|pickup|return)\\b|[,.;]|$)").matcher(raw);
        String city=location.find()?location.group(1).trim():"";
        Matcher dates=Pattern.compile("\\b(20\\d{2}-\\d{2}-\\d{2})\\b").matcher(raw); LocalDate pickup=null,ret=null;
        try {if(dates.find()){pickup=LocalDate.parse(dates.group(1)); if(dates.find())ret=LocalDate.parse(dates.group(1));}}catch(DateTimeParseException ignored){}
        String keywords=raw.replaceAll("(?i)(under|below|less than|upto|up to|budget(?: of)?|within)\\s*₹?\\s*[0-9,]+(?:\\.[0-9]{1,2})?", " ")
            .replaceAll("(?i)\\b(\\d{1,2})\\s*[- ]?seater\\b|\\b(for|upto|up to)\\s*\\d{1,2}\\s*(people|passengers|persons)\\b", " ")
            .replaceAll("(?i)\\b(?:in|near|around|to)\\s+(?!travel\\b|travelling\\b|traveling\\b|go\\b|going\\b)[A-Za-z][A-Za-z .'-]{1,45}(?=\\s+(?:for|under|below|from|on|starting|pickup|return)\\b|[,.;]|$)", " ")
            .replaceAll("\\b20\\d{2}-\\d{2}-\\d{2}\\b", " ")
            .replaceAll("(?i)\\b(show me|assist me|assist|assistance|help me|help|support|guide me|guidance|find|search|looking for|please|want|need|available|availability|for rent|rent|rental|hire|book|a|an|the|in|on|about|regarding|near|around)\\b", " ")
            .replaceAll("[^\\p{L}\\p{N} ]"," ").replaceAll("\\s+"," ").trim();
        boolean rental=raw.matches("(?is).*(\\b(vehicle|vehicles|car|cars|taxi|cab|suv|sedan|hatchback|bus|van|bike|motorcycle|rental|rent|rented|renting|hire|hiring)\\b).*");
        return new SearchIntent(rental?"RENTAL":"PRODUCT",keywords,null,max,"",seatCount,pickup,ret,city,false);
    }
    private String clean(String s){if(s==null)return "";String v=s.trim();return v.substring(0,Math.min(v.length(),120));}
    private BigDecimal decimal(JsonNode n){if(n==null||n.isNull()||!n.isNumber())return null;return n.decimalValue().max(BigDecimal.ZERO);}
    private Integer integer(JsonNode n){return n==null||!n.canConvertToInt()?null:Math.max(1,Math.min(60,n.asInt()));}
    private LocalDate date(String s){try{return s==null||s.isBlank()?null:LocalDate.parse(s);}catch(DateTimeParseException e){return null;}}
    public record SearchIntent(String module,String keywords,BigDecimal minPrice,BigDecimal maxPrice,String category,Integer seats,LocalDate pickupDate,LocalDate returnDate,String location,boolean aiAssisted) {}
}
