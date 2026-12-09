package org.delcom.ifs25012springbootcsbot.framework.auth;

import org.delcom.ifs25012springbootcsbot.domain.PasswordHasher;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.util.UUID;

/** Sesi login: VaadinSession + cookie bertanda tangan (dipakai bila sesi server habis). */
public final class AuthSession {
    private static final String KEY = "csbot_user_id";
    private static final String LOGGED_OUT_KEY = "csbot_logged_out";
    private static final String COOKIE = "csbot_uid";
    private static final String SECRET = System.getProperty("SESSION_SECRET", UUID.randomUUID().toString());

    private AuthSession() {}

    public static void login(User u) {
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(KEY, u.id());
        s.setAttribute(LOGGED_OUT_KEY, null);
        cookie(u.id() + "." + sign(u.id()), 8 * 3600);
    }

    public static void logout() {
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(KEY, null);
        s.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        cookie("", 0);
    }

    public static User currentUser(IUserRepository repo) {
        VaadinSession s = VaadinSession.getCurrent();
        if (s == null || Boolean.TRUE.equals(s.getAttribute(LOGGED_OUT_KEY))) return null;
        Integer id = (Integer) s.getAttribute(KEY);
        if (id == null) {
            id = fromCookie();
            if (id != null) s.setAttribute(KEY, id);
        }
        return id == null ? null : repo.findById(id).orElse(null);
    }

    private static Integer fromCookie() {
        Cookie[] cookies = VaadinService.getCurrentRequest().getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (!COOKIE.equals(c.getName())) continue;
            String[] parts = c.getValue().split("\\.");
            try {
                if (parts.length == 2 && sign(Integer.parseInt(parts[0])).equals(parts[1])) return Integer.parseInt(parts[0]);
            } catch (NumberFormatException ignored) { }
        }
        return null;
    }

    private static String sign(int id) { return PasswordHasher.hash(id + ":" + SECRET); }

    private static void cookie(String value, int maxAge) {
        Cookie c = new Cookie(COOKIE, value);
        c.setPath("/");
        c.setHttpOnly(true);
        c.setMaxAge(maxAge);
        VaadinService.getCurrentResponse().addCookie(c);
    }
}
