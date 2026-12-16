package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.adapter.presenter.ChatPresenter;
import org.delcom.ifs25012springbootcsbot.domain.entity.ChatMessage;
import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.ChatUseCase;
import org.delcom.ifs25012springbootcsbot.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import java.util.List;

/** Admin: lihat riwayat obrolan pengguna lain (read-only). */
@Route(value = "user-chats", layout = MainLayout.class)
@PageTitle("Obrolan Pengguna")
public class UserChatsView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository repo;
    private final UserUseCase users;
    private final ChatUseCase chat;
    private final ChatPresenter presenter;

    public UserChatsView(IUserRepository repo, UserUseCase users, ChatUseCase chat, ChatPresenter presenter) {
        getElement().setAttribute("role", "main");
        this.repo = repo; this.users = users; this.chat = chat; this.presenter = presenter;
        setSizeFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(repo);
        if (me == null) { event.forwardTo(LoginView.class); return; }
        if (me.role() != Role.ADMIN) { event.forwardTo(ChatView.class); return; }
        try {
            String id = event.getLocation().getQueryParameters().getParameters()
                    .getOrDefault("userId", List.of("")).get(0);
            User target = users.get(Integer.parseInt(id));
            Grid<ChatMessage> grid = new Grid<>();
            grid.addColumn(m -> presenter.time(m.createdAt())).setHeader("Waktu").setWidth("190px").setFlexGrow(0);
            grid.addColumn(m -> m.sender().name()).setHeader("Pengirim").setWidth("110px").setFlexGrow(0);
            grid.addColumn(ChatMessage::content).setHeader("Pesan");
            grid.setItems(chat.history(target.id()));
            removeAll();
            add(new H2("Obrolan: " + target.fullName() + " (hanya baca)"), grid);
            setFlexGrow(1, grid);
        } catch (DomainException | NumberFormatException e) {
            Dialogs.toast("Pengguna tidak valid");
            event.forwardTo(UsersView.class);
        }
    }
}
