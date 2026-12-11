package org.delcom.ifs25012springbootcsbot.adapter.ai;

import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GeminiAiGatewayTest {
    @Test
    void extractsTextFromTheFirstCandidatePart() throws Exception {
        String response = """
                {"candidates":[{"content":{"parts":[{"text":"Halo, toko buka."}]}}]}
                """;

        assertEquals("Halo, toko buka.", GeminiAiGateway.extractText(response));
    }

    @Test
    void rejectsResponsesWithoutCandidateText() {
        String response = """
                {"candidates":[{"content":{"parts":[]}}]}
                """;

        assertThrows(DomainException.class, () -> GeminiAiGateway.extractText(response));
    }

    @Test
    void extractsAndRejectsMalformedOrBlankPayloads() throws Exception {
        assertThrows(DomainException.class, () -> GeminiAiGateway.extractText("{"));
        assertThrows(DomainException.class, () -> GeminiAiGateway.extractText(
                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"  \"}]}}]}"));
        assertEquals("\"quote\\\" slash\\\\ line\\n tab\\t return\\r back\\b form\\f \\u0001\"",
                GeminiAiGateway.quote("quote\" slash\\ line\n tab\t return\r back\b form\f \u0001"));
    }

    @Test
    void handlesSuccessHttpErrorsIoFailuresAndInterruptionsWithoutNetwork() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        GeminiAiGateway gateway = new GeminiAiGateway(http, " key ", " model ");
        List<ChatMessage> history = List.of(
                new ChatMessage(1, 3, Sender.USER, "A\"B", LocalDateTime.now()),
                new ChatMessage(2, 3, Sender.BOT, "jawab", LocalDateTime.now()));

        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"OK\"}]}}]}");
        assertEquals("OK", gateway.reply("prompt", history));

        when(response.statusCode()).thenReturn(403);
        when(response.body()).thenReturn("{\"error\":{\"message\":\"forbidden\"}}");
        assertEquals("Gemini API HTTP 403: forbidden",
                assertThrows(DomainException.class, () -> gateway.reply("prompt", history)).getMessage());
        when(response.body()).thenReturn("{");
        assertTrue(assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage()
                .contains("Gemini API HTTP 403: Respons error"));
        when(response.body()).thenReturn("{}");
        assertEquals("Gemini API HTTP 403",
                assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage());

        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("offline"));
        assertEquals("Gagal menghubungi Gemini: offline",
                assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage());
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException(""));
        assertEquals("Gagal menghubungi Gemini: IOException",
                assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage());
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException((String) null));
        assertEquals("Gagal menghubungi Gemini: IOException",
                assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage());
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException());
        try {
            assertEquals("Permintaan Gemini dibatalkan",
                    assertThrows(DomainException.class, () -> gateway.reply("prompt", List.of())).getMessage());
            org.junit.jupiter.api.Assertions.assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
