package org.delcom.ifs25012springbootcsbot.adapter.ai;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.gateway.IAiGateway;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import java.util.List;
import java.util.Locale;

/** Cadangan tanpa API key: jawaban berbasis kata kunci, supaya aplikasi tetap bisa didemokan. */
public class RuleBasedAiGateway implements IAiGateway {
    private final IProductRepository products;

    public RuleBasedAiGateway(IProductRepository products) { this.products = products; }

    @Override
    public String reply(String systemPrompt, List<ChatMessage> history) {
        String m = history.get(history.size() - 1).content().toLowerCase();
        if (m.contains("buka") || m.contains("jam operasional")) return "Kami buka 08.00-20.00 setiap hari.";
        if (m.contains("kirim") || m.contains("ongkir")) return "Pengiriman 2-4 hari kerja, ongkir dihitung saat checkout.";
        if (m.contains("retur")) return "Retur maksimal 7 hari jika barang cacat.";
        if (m.contains("bayar")) return "Pembayaran: transfer bank, QRIS, COD.";
        for (Product p : products.findAll()) {
            if (m.contains(p.name().toLowerCase().split(" ")[0])) {
                return String.format(Locale.US, "%s: Rp %,d, %s.", p.name(), p.price(),
                        p.stock() > 0 ? "stok " + p.stock() : "stok habis");
            }
        }
        return "(Mode demo, API key belum diisi) Silakan tanya tentang produk, jam buka, atau pengiriman.";
    }
}
