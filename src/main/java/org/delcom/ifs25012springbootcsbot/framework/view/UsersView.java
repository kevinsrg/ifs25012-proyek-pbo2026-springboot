package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import java.util.Map;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository repo;

    public UsersView(UserUseCase users, IUserRepository repo) {
        getElement().setAttribute("role", "main");
        this.repo = repo;
        setSizeFull();
        Grid<User> grid = new Grid<>();
        grid.addColumn(User::id).setHeader("ID").setSortable(true).setWidth("80px").setFlexGrow(0);
        grid.addColumn(User::username).setHeader("Username").setSortable(true);
        grid.addColumn(User::fullName).setHeader("Nama").setSortable(true);
        grid.addColumn(u -> u.role().name()).setHeader("Role");
        grid.addComponentColumn(u -> new Button("Lihat obrolan", e -> UI.getCurrent().navigate("user-chats",
                QueryParameters.simple(Map.of("userId", String.valueOf(u.id())))))).setHeader("Aksi");
        grid.setItems(users.list());
        add(new H2("Daftar Pengguna"), grid);
        setFlexGrow(1, grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User u = AuthSession.currentUser(repo);
        if (u == null) event.forwardTo(LoginView.class);
        else if (u.role() != Role.ADMIN) event.forwardTo(ChatView.class);
    }
}
