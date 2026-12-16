package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;

@Route("register")
@PageTitle("Daftar")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        TextField fullName = new TextField("Nama lengkap");
        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);
        Button register = new Button("Daftar");
        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        register.addClickListener(e -> {
            bar.setVisible(true);
            try {
                auth.register(username.getValue(), fullName.getValue(), password.getValue());
                Dialogs.toast("Registrasi berhasil, silakan masuk");
                UI.getCurrent().navigate("login");
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            } finally {
                bar.setVisible(false);
            }
        });
        H1 heading = new H1("Daftar Akun");
        heading.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        VerticalLayout card = new VerticalLayout(heading, fullName, username, password, bar,
                register, new RouterLink("Sudah punya akun? Masuk", LoginView.class));
        card.addClassName("card");
        card.setWidth("360px");
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(ChatView.class);
    }
}
