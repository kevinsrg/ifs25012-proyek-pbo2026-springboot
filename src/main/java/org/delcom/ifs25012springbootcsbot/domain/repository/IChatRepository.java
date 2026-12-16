package org.delcom.ifs25012springbootcsbot.domain.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import java.util.List;

public interface IChatRepository extends IRepository<ChatMessage, Integer> {
    List<ChatMessage> findByUserId(int userId);
    void deleteByUserId(int userId);
}
