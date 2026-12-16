package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.gateway.IAiGateway;
import org.delcom.ifs25012springbootcsbot.domain.repository.IChatRepository;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatUseCaseTest {
    @Test
    void systemPromptIncludesShippingAndPaymentPolicies() {
        IProductRepository products = mock(IProductRepository.class);
        when(products.findAll()).thenReturn(List.of());
        ChatUseCase chat = new ChatUseCase(mock(IChatRepository.class), products,
                mock(IAiGateway.class), "Toko Maju Jaya");

        String prompt = chat.systemPrompt();

        assertTrue(prompt.contains("seluruh pulau di Indonesia"));
        assertTrue(prompt.contains("JNE, J&T, dan SiCepat"));
        assertTrue(prompt.contains("transfer bank dan QRIS"));
        assertFalse(prompt.contains("COD"));
    }

    @Test
    void askPropagatesAiFailureInsteadOfSavingItAsAReply() throws Exception {
        IChatRepository chats = mock(IChatRepository.class);
        IProductRepository products = mock(IProductRepository.class);
        IAiGateway ai = mock(IAiGateway.class);
        when(products.findAll()).thenReturn(List.of());
        when(chats.findByUserId(7)).thenReturn(List.of(
                new ChatMessage(null, 7, Sender.USER, "Halo", LocalDateTime.now())));
        when(chats.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ai.reply(anyString(), anyList())).thenThrow(new DomainException("Gemini HTTP 403"));
        ChatUseCase chat = new ChatUseCase(chats, products, ai, "Toko");

        assertThrows(DomainException.class, () -> chat.ask(7, "Halo"));
        verify(chats, times(1)).save(any(ChatMessage.class));
    }

    @Test
    void eachQuestionUsesLatestProductStockFromRepository() throws Exception {
        IChatRepository chats = mock(IChatRepository.class);
        IProductRepository products = mock(IProductRepository.class);
        IAiGateway ai = mock(IAiGateway.class);
        when(products.findAll()).thenReturn(
                List.of(new Product(1, "Kaos", "Pakaian", 65000, 5, null, null)),
                List.of(new Product(1, "Kaos", "Pakaian", 65000, 0, null, null)));
        when(chats.findByUserId(7)).thenReturn(List.of(
                new ChatMessage(null, 7, Sender.USER, "Cek stok", LocalDateTime.now())));
        when(chats.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ai.reply(anyString(), anyList())).thenReturn("Baik");
        ChatUseCase chat = new ChatUseCase(chats, products, ai, "Toko");

        chat.ask(7, "Cek stok");
        chat.ask(7, "Cek stok lagi");

        ArgumentCaptor<String> prompts = ArgumentCaptor.forClass(String.class);
        verify(ai, times(2)).reply(prompts.capture(), anyList());
        assertTrue(prompts.getAllValues().get(0).contains("stok 5"));
        assertTrue(prompts.getAllValues().get(1).contains("stok 0"));
        verify(products, times(2)).findAll();
    }

    @Test
    void validatesQuestionLengthAndProvidesHistoryAndClearOperations() throws Exception {
        IChatRepository chats = mock(IChatRepository.class);
        IProductRepository products = mock(IProductRepository.class);
        IAiGateway ai = mock(IAiGateway.class);
        when(products.findAll()).thenReturn(List.of(
                new Product(1, "Thing", "Gear", 1_234, 2, "Durable", null)));
        List<ChatMessage> stored = new java.util.ArrayList<>(List.of(
                new ChatMessage(1, 8, Sender.BOT, "out-of-window", LocalDateTime.now()),
                new ChatMessage(2, 8, Sender.USER, "recent", LocalDateTime.now())));
        when(chats.findByUserId(8)).thenAnswer(call -> stored);
        when(chats.save(any(ChatMessage.class))).thenAnswer(call -> {
            ChatMessage message = call.getArgument(0);
            if (message.sender() == Sender.USER) stored.add(message);
            return message;
        });
        when(ai.reply(anyString(), anyList())).thenReturn("OK");
        ChatUseCase chat = new ChatUseCase(chats, products, ai, "Store");

        assertThrows(org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException.class,
                () -> chat.ask(8, null));
        assertThrows(org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException.class,
                () -> chat.ask(8, " \t"));
        assertThrows(org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException.class,
                () -> chat.ask(8, "x".repeat(501)));
        chat.ask(8, " question ");
        ArgumentCaptor<List<ChatMessage>> history = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(ai).reply(prompt.capture(), history.capture());
        assertTrue(prompt.getValue().contains("- Thing (Gear): Rp 1,234, stok 2. Durable"));
        assertEquals("recent", history.getValue().get(0).content());
        assertEquals("question", history.getValue().get(1).content());
        assertEquals(chats.findByUserId(8), chat.history(8));
        chat.clear(8);
        verify(chats).deleteByUserId(8);
    }

    @Test
    void trimsLeadingBotMessagesAndHandlesBotOnlyHistory() throws Exception {
        IChatRepository chats = mock(IChatRepository.class);
        IProductRepository products = mock(IProductRepository.class);
        IAiGateway ai = mock(IAiGateway.class);
        when(products.findAll()).thenReturn(List.of());
        when(chats.findByUserId(2)).thenReturn(List.of(
                new ChatMessage(1, 2, Sender.BOT, "old bot", LocalDateTime.now()),
                new ChatMessage(2, 2, Sender.USER, "question", LocalDateTime.now())));
        when(chats.save(any(ChatMessage.class))).thenAnswer(call -> call.getArgument(0));
        when(ai.reply(anyString(), anyList())).thenReturn("answer");
        ChatUseCase chat = new ChatUseCase(chats, products, ai, "Store");
        chat.ask(2, "new question");
        ArgumentCaptor<List<ChatMessage>> histories = ArgumentCaptor.forClass(List.class);
        verify(ai).reply(anyString(), histories.capture());
        assertTrue(histories.getValue().stream().noneMatch(m -> m.content().equals("old bot")));

        when(chats.findByUserId(2)).thenReturn(List.of(
                new ChatMessage(3, 2, Sender.BOT, "only bot", LocalDateTime.now())));
        chat.ask(2, "another");
        verify(ai, times(2)).reply(anyString(), histories.capture());
        assertTrue(histories.getAllValues().get(2).isEmpty());
    }

    @Test
    void limitsAiHistoryToTenMessagesStartingAtTheFirstUserMessage() throws Exception {
        IChatRepository chats = mock(IChatRepository.class);
        IProductRepository products = mock(IProductRepository.class);
        IAiGateway ai = mock(IAiGateway.class);
        List<ChatMessage> previous = new java.util.ArrayList<>();
        for (int i = 0; i < 11; i++) {
            previous.add(new ChatMessage(i, 2, i == 2 ? Sender.USER : (i == 0 ? Sender.USER : Sender.BOT),
                    "message-" + i, LocalDateTime.now()));
        }
        when(chats.findByUserId(2)).thenReturn(previous);
        when(chats.save(any(ChatMessage.class))).thenAnswer(call -> call.getArgument(0));
        when(products.findAll()).thenReturn(List.of());
        when(ai.reply(anyString(), anyList())).thenReturn("answer");
        ChatUseCase chat = new ChatUseCase(chats, products, ai, "Store");

        chat.ask(2, "new question");

        ArgumentCaptor<List<ChatMessage>> histories = ArgumentCaptor.forClass(List.class);
        verify(ai).reply(anyString(), histories.capture());
        assertEquals(9, histories.getValue().size());
        assertEquals("message-2", histories.getValue().getFirst().content());
    }
}
