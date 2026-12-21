package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private boolean built;

    public MainLayout(IUserRepository users) { this.users = users; }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User u = AuthSession.currentUser(users);
        if (u == null) { event.forwardTo(LoginView.class); return; }
        if (!built) { built = true; build(u); }
    }

    private void build(User u) {
        Span title = new Span("Asisten Virtual Maju Jaya");
        title.addClassName("app-brand-title");
        title.getStyle().set("font-size", "1.1em").set("margin", "0").set("min-width", "0")
                .set("overflow", "hidden").set("text-overflow", "ellipsis");
        Icon brandIcon = VaadinIcon.HEADSET.create();
        brandIcon.addClassName("app-brand-icon");
        HorizontalLayout brand = new HorizontalLayout(brandIcon, title);
        brand.addClassName("app-brand");
        brand.setSpacing(false);
        brand.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        brand.getStyle().set("gap", "8px").set("min-width", "0");
        Avatar avatar = new Avatar(u.fullName());
        if (u.photoPath() != null) avatar.setImage("/uploads/" + u.photoPath());
        avatar.getStyle().set("cursor", "pointer");
        ContextMenu menu = new ContextMenu(avatar);
        menu.setOpenOnClick(true);
        menu.addItem("Profil", e -> UI.getCurrent().navigate("profile"));
        menu.addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("/login");
        });
        HorizontalLayout bar = new HorizontalLayout(new DrawerToggle(), brand, avatar);
        bar.setWidthFull();
        bar.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        bar.getStyle().set("padding", "0 12px");
        bar.getElement().setAttribute("role", "banner");
        addToNavbar(bar);

        SideNav nav = new SideNav();
        nav.getElement().setAttribute("role", "navigation");
        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        nav.addItem(new SideNavItem("Obrolan", "/", VaadinIcon.CHAT.create()));
        nav.addItem(new SideNavItem("Produk", "/products", VaadinIcon.PACKAGE.create()));
        if (u.role() == Role.ADMIN) nav.addItem(new SideNavItem("Pengguna", "/users", VaadinIcon.USERS.create()));
        addToDrawer(nav);
    }
}
