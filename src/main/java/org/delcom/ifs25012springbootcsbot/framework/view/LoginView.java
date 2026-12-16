package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;

@Route("login")
@PageTitle("Masuk")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        username.setId("login-username");
        PasswordField password = new PasswordField("Password");
        password.setId("login-password");
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);
        Button login = new Button("Masuk");
        login.setId("login-submit");
        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        login.addClickShortcut(Key.ENTER);
        login.addClickListener(e -> {
            bar.setVisible(true);
            try {
                User u = auth.login(username.getValue(), password.getValue());
                AuthSession.login(u);
                UI.getCurrent().navigate("");
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            } finally {
                bar.setVisible(false);
            }
        });
        H1 heading = new H1("Masuk");
        heading.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        VerticalLayout card = new VerticalLayout(heading, username, password, bar, login,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        card.addClassName("card");
        card.setWidth("360px");
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(ChatView.class);
    }
}
