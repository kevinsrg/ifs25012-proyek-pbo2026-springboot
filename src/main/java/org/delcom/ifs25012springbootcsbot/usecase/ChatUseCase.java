package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.Sender;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.gateway.IAiGateway;
import org.delcom.ifs25012springbootcsbot.domain.repository.IChatRepository;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ChatUseCase {
    private static final int MAX_LENGTH = 500;
    private static final int HISTORY_SIZE = 10;

    private final IChatRepository chats;
    private final IProductRepository products;
    private final IAiGateway ai;
    private final String storeName;

    public ChatUseCase(IChatRepository chats, IProductRepository products, IAiGateway ai, String storeName) {
        this.chats = chats; this.products = products; this.ai = ai; this.storeName = storeName;
    }

    /** Simpan pertanyaan, minta jawaban AI (konteks = data produk di DB), simpan jawaban. */
    public ChatMessage ask(int userId, String question) throws DomainException {
        if (question == null || question.isBlank()) throw new ValidationException("Pertanyaan tidak boleh kosong");
        if (question.length() > MAX_LENGTH) throw new ValidationException("Pertanyaan maksimal 500 karakter");
        chats.save(new ChatMessage(null, userId, Sender.USER, question.trim(), LocalDateTime.now()));
        String answer = ai.reply(systemPrompt(), recent(userId));
        return chats.save(new ChatMessage(null, userId, Sender.BOT, answer, LocalDateTime.now()));
    }

    public List<ChatMessage> history(int userId) { return chats.findByUserId(userId); }

    public void clear(int userId) { chats.deleteByUserId(userId); }

    private List<ChatMessage> recent(int userId) {
        List<ChatMessage> all = chats.findByUserId(userId);
        List<ChatMessage> tail = all.subList(Math.max(0, all.size() - HISTORY_SIZE), all.size());
        int i = 0;
        while (i < tail.size() && tail.get(i).sender() != Sender.USER) i++; // API wajib mulai dari user
        return tail.subList(i, tail.size());
    }

    String systemPrompt() {
        String katalog = products.findAll().stream().map(this::line).collect(Collectors.joining("\n"));
        return """
                Kamu adalah asisten customer service %s. Jawab ramah, singkat, dalam Bahasa Indonesia.
                Jawab HANYA berdasarkan data di bawah. Jika informasi tidak ada, katakan tidak tahu
                dan arahkan pelanggan menghubungi admin (WhatsApp 0812-0000-0000).
                Jangan mengarang harga, stok, atau kebijakan.
                Jangan menarasikan proses internal atau mengaku melihat gambar; chat ini hanya menerima teks.

                KATALOG PRODUK:
                %s

                KEBIJAKAN TOKO:
                - Jam buka: 08.00-20.00 setiap hari.
                - Melayani pengiriman ke seluruh pulau di Indonesia menggunakan JNE, J&T, dan SiCepat.
                - Estimasi pengiriman 2-4 hari kerja, ongkir dihitung saat checkout.
                - Retur maksimal 7 hari jika barang cacat.
                - Pembayaran: transfer bank dan QRIS.
                """.formatted(storeName, katalog.isEmpty() ? "(belum ada produk)" : katalog);
    }

    private String line(Product p) {
        return String.format(Locale.US, "- %s (%s): Rp %,d, stok %d. %s",
                p.name(), p.category(), p.price(), p.stock(), p.description() == null ? "" : p.description());
    }
}
