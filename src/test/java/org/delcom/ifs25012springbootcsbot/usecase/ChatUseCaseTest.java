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
}
