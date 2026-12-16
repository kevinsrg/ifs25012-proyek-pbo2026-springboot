package org.delcom.ifs25012springbootcsbot.domain.gateway;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import java.util.List;

/** Port ke layanan AI. Implementasi ada di adapter/ai. */
public interface IAiGateway {
    String reply(String systemPrompt, List<ChatMessage> history) throws DomainException;
}
