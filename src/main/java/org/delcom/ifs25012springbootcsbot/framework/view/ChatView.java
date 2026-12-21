package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.adapter.presenter.ChatPresenter;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.ChatUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Obrolan - Asisten Virtual Maju Jaya")
public class ChatView extends VerticalLayout {
    private static final Logger log = LoggerFactory.getLogger(ChatView.class);
    private final ChatUseCase chat;
    private final ChatPresenter presenter;
    private final User user;
    private final Div list = new Div();
    private final TextField input = new TextField();
    private final Button send = new Button("Kirim");
    private final Button clear = new Button("Hapus riwayat");
    private final ProgressBar bar = new ProgressBar();
    private final List<Button> quickReplyButtons = new ArrayList<>();

    public ChatView(ChatUseCase chat, ChatPresenter presenter, IUserRepository users) {
        getElement().setAttribute("role", "main");
        this.chat = chat;
        this.presenter = presenter;
        this.user = AuthSession.currentUser(users);
        if (user == null) return; // MainLayout akan mengalihkan ke /login
        chat.clear(user.id());
        setSizeFull();
        list.addClassName("chat-list");
        H1 heading = new H1("Obrolan Asisten Virtual");
        bar.setIndeterminate(true);
        bar.setVisible(false);
        input.setPlaceholder("Tanya produk, stok, pengiriman... (maks. 500 karakter)");
        input.setWidthFull();
        input.setMaxLength(500);
        input.addClassName("chat-input");
        send.addClickShortcut(Key.ENTER);
        send.addClassName("chat-send");
        send.addClickListener(e -> sendMessage(input.getValue()));
        clear.addClickListener(e -> {
            chat.clear(user.id());
            list.removeAll();
            welcome();
        });
        clear.addClassName("chat-clear");
        Div quickReplies = new Div();
        quickReplies.addClassName("quick-replies");
        for (String question : List.of(
                "Daftar produk tersedia",
                "Info pengiriman luar pulau",
                "Metode pembayaran")) {
            Button quickReply = new Button(question, e -> sendMessage(question));
            quickReply.addClassName("quick-reply");
            quickReplyButtons.add(quickReply);
            quickReplies.add(quickReply);
        }
        HorizontalLayout row = new HorizontalLayout(input, send, clear);
        row.addClassName("chat-controls");
        row.setWidthFull();
        add(heading, list, bar, quickReplies, row);
        setFlexGrow(1, list);

        welcome();
    }

    private void welcome() {
        bubble("Halo! Saya asisten virtual toko. Tanyakan soal produk, stok, harga, pengiriman, atau pembayaran.",
                false, "");
    }

    private void sendMessage(String text) {
        if (text == null || text.isBlank()) return;
        String question = text.trim();
        if (question.equals(input.getValue().trim())) input.clear();
        bubble(question, true, presenter.time(LocalDateTime.now()));
        setBusy(true);
        Div typing = typingIndicator();
        UI ui = UI.getCurrent();
        CompletableFuture.runAsync(() -> {
            String reply;
            try {
                reply = chat.ask(user.id(), question).content();
            } catch (DomainException e) {
                reply = e.getMessage();
            } catch (RuntimeException e) {
                log.error("Gagal memproses pesan obrolan untuk pengguna {}", user.id(), e);
                reply = "Terjadi kesalahan saat memproses pesan. Silakan coba lagi.";
            }
            String finalReply = reply;
            ui.access(() -> {
                typing.removeFromParent();
                bubble(finalReply, false, presenter.time(LocalDateTime.now()));
                setBusy(false);
                input.focus();
            });
        });
    }

    private void setBusy(boolean busy) {
        bar.setVisible(busy);
        send.setEnabled(!busy);
        input.setEnabled(!busy);
        clear.setEnabled(!busy);
        quickReplyButtons.forEach(button -> button.setEnabled(!busy));
    }

    private Div typingIndicator() {
        Div indicator = new Div(new Span("Asisten sedang mengetik..."));
        indicator.addClassNames("msg", "msg-bot", "msg-typing");
        list.add(indicator);
        scrollToBottom();
        return indicator;
    }

    private void bubble(String text, boolean mine, String time) {
        Div b = new Div(new Span(text), new Span(time));
        b.getChildren().skip(1).findFirst().ifPresent(c -> c.getElement().getClassList().add("msg-time"));
        b.addClassNames("msg", mine ? "msg-user" : "msg-bot");
        list.add(b);
        scrollToBottom();
    }

    private void scrollToBottom() {
        list.getElement().executeJs("requestAnimationFrame(() => { this.scrollTop = this.scrollHeight; })");
    }
}
