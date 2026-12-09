package org.delcom.ifs25012springbootcsbot.adapter.presenter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ChatPresenter {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.of("id", "ID"));

    public String rupiah(long value) { return String.format(Locale.US, "Rp %,.2f", (double) value); }

    public String time(LocalDateTime t) { return t.format(FMT); }

    public String stock(int s) { return s > 0 ? s + " tersedia" : "Habis"; }
}
