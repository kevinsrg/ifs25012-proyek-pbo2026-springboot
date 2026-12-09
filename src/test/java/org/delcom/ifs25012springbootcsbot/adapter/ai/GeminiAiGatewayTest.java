package org.delcom.ifs25012springbootcsbot.adapter.ai;

import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
