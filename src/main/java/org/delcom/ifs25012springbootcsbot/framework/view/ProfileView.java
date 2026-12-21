package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.adapter.storage.FileStorage;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil")
public class ProfileView extends VerticalLayout {

    public ProfileView(UserUseCase users, FileStorage storage, IUserRepository repo) {
        getElement().setAttribute("role", "main");
        User user = AuthSession.currentUser(repo);
        if (user == null) return;
        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) avatar.setImage("/uploads/" + user.photoPath());
        avatar.setHeight("80px");
        avatar.setWidth("80px");

        TextField name = new TextField("Nama lengkap");
        name.setValue(user.fullName());
        PasswordField pass = new PasswordField("Password baru (kosongkan bila tidak diganti)");
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            try {
                users.updateProfile(user.id(), name.getValue(), pass.getValue());
                Dialogs.toast("Profil disimpan");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        });

        UI ui = UI.getCurrent();
        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            try {
                users.updatePhoto(user.id(), storage.save(meta.fileName(), data));
                ui.access(() -> { Dialogs.toast("Foto diperbarui"); ui.getPage().reload(); });
            } catch (DomainException ex) {
                ui.access(() -> Dialogs.toast(ex.getMessage()));
            }
        }));
        upload.setMaxFiles(1);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");

        VerticalLayout card = new VerticalLayout(new H1("Profil"), avatar, new Span("@" + user.username()),
                name, pass, save, new Span("Ganti foto profil"), upload);
        card.addClassName("card");
        card.setMaxWidth("420px");
        add(card);
    }
}
