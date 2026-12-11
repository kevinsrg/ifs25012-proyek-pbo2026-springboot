package org.delcom.ifs25012springbootcsbot.adapter.presenter;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ChatPresenterTest {
    private final ChatPresenter presenter = new ChatPresenter();

    @Test
    void formatsPriceTimeAndStock() {
        assertEquals("Rp 1,234.00", presenter.rupiah(1234));
        assertEquals("10 Des 2026 20:30", presenter.time(LocalDateTime.of(2026, 12, 10, 20, 30)));
        assertEquals("2 tersedia", presenter.stock(2));
        assertEquals("Habis", presenter.stock(0));
        assertEquals("Habis", presenter.stock(-1));
    }
}
