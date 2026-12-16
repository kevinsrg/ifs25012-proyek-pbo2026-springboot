package org.delcom.ifs25012springbootcsbot.domain.entity;

import java.time.LocalDateTime;

public record ChatMessage(Integer id, int userId, Sender sender, String content, LocalDateTime createdAt) {
}
