package org.delcom.ifs25012springbootcsbot.adapter.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.gateway.IAiGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/** Adapter ke Gemini Developer API. */
public class GeminiAiGateway implements IAiGateway {
    private static final Logger log = LoggerFactory.getLogger(GeminiAiGateway.class);
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private final HttpClient http;
    private final String apiKey;
    private final String model;

    public GeminiAiGateway(String apiKey, String model) {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build(), apiKey, model);
    }

    GeminiAiGateway(HttpClient http, String apiKey, String model) {
        this.http = http;
        this.apiKey = apiKey.trim();
        this.model = model.trim();
    }

    @Override
    public String reply(String systemPrompt, List<ChatMessage> history) throws DomainException {
        StringBuilder msgs = new StringBuilder("[");
        for (int i = 0; i < history.size(); i++) {
            ChatMessage m = history.get(i);
            if (i > 0) msgs.append(',');
            msgs.append("{\"role\":\"").append(m.sender() == Sender.USER ? "user" : "model")
                .append("\",\"parts\":[{\"text\":").append(quote(m.content())).append("}]}");
        }
        msgs.append(']');
        String body = "{\"systemInstruction\":{\"parts\":[{\"text\":" + quote(systemPrompt)
                + "}]},\"contents\":" + msgs + ",\"generationConfig\":{\"maxOutputTokens\":1024}}";
        URI endpoint = URI.create(API_URL + model + ":generateContent");
        try {
            HttpRequest req = HttpRequest.newBuilder(endpoint)
                    .timeout(Duration.ofSeconds(90))
                    .header("x-goog-api-key", apiKey)
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                String detail = errorDetail(res.body());
                log.error("Gemini API returned HTTP {} for {}: {}", res.statusCode(), endpoint, detail);
                throw new DomainException("Gemini API HTTP " + res.statusCode()
                        + (detail.isBlank() ? "" : ": " + detail));
            }
            return extractText(res.body());
        } catch (IOException e) {
            log.error("Gemini connection failed for {} ({}): {}", endpoint,
                    e.getClass().getSimpleName(), e.getMessage(), e);
            String detail = e.getMessage() == null || e.getMessage().isBlank()
                    ? e.getClass().getSimpleName() : e.getMessage();
            throw new DomainException("Gagal menghubungi Gemini: " + detail);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Gemini request interrupted for {}", endpoint, e);
            throw new DomainException("Permintaan Gemini dibatalkan");
        }
    }

    static String extractText(String responseBody) throws DomainException {
        try {
            JsonNode text = JSON.readTree(responseBody)
                    .path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text");
            if (!text.isTextual() || text.asText().isBlank()) {
                throw new DomainException("Respons Gemini tidak berisi teks pada candidates[0].content.parts[0].text");
            }
            return text.asText();
        } catch (JsonProcessingException e) {
            throw new DomainException("Respons Gemini bukan JSON yang valid");
        }
    }

    private static String errorDetail(String responseBody) {
        try {
            return JSON.readTree(responseBody).path("error").path("message").asText("");
        } catch (JsonProcessingException e) {
            return "Respons error tidak dapat dibaca sebagai JSON";
        }
    }

    static String quote(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\t' -> b.append("\\t");
                case '\r' -> b.append("\\r");
                case '\b' -> b.append("\\b");
                case '\f' -> b.append("\\f");
                default -> { if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c); }
            }
        }
        return b.append('"').toString();
    }

}
