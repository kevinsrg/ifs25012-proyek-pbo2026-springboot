package org.delcom.ifs25012springbootcsbot.adapter.ai;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RuleBasedAiGatewayTest {
    @Test
    void answersPoliciesProductsAndFallback() {
        IProductRepository products = mock(IProductRepository.class);
        when(products.findAll()).thenReturn(List.of(
                new Product(1, "Jam Digital", "Aksesoris", 120_000, 4, null, null),
                new Product(2, "Tas Kecil", "Aksesoris", 95_000, 0, null, null)));
        RuleBasedAiGateway ai = new RuleBasedAiGateway(products);
        assertEquals("Kami buka 08.00-20.00 setiap hari.", reply(ai, "Jam buka"));
        assertEquals("Kami buka 08.00-20.00 setiap hari.", reply(ai, "jam operasional"));
        assertEquals("Pengiriman 2-4 hari kerja, ongkir dihitung saat checkout.", reply(ai, "bisa kirim?"));
        assertEquals("Pengiriman 2-4 hari kerja, ongkir dihitung saat checkout.", reply(ai, "berapa ongkir"));
        assertEquals("Retur maksimal 7 hari jika barang cacat.", reply(ai, "retur barang"));
        assertEquals("Pembayaran: transfer bank, QRIS, COD.", reply(ai, "cara bayar"));
        assertEquals("Jam Digital: Rp 120,000, stok 4.", reply(ai, "harga jam"));
        assertEquals("Tas Kecil: Rp 95,000, stok habis.", reply(ai, "stok tas"));
        assertEquals("(Mode demo, API key belum diisi) Silakan tanya tentang produk, jam buka, atau pengiriman.",
                reply(ai, "halo"));
    }

    private String reply(RuleBasedAiGateway gateway, String content) {
        return gateway.reply("", List.of(new org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage(
                1, 1, Sender.USER, content, LocalDateTime.now())));
    }
}
