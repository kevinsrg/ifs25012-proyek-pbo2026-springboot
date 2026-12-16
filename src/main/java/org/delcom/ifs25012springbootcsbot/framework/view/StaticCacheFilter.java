package org.delcom.ifs25012springbootcsbot.framework.view;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Cache panjang untuk aset yang URL-nya berubah setiap kali isinya berubah. */
@Component
public class StaticCacheFilter extends OncePerRequestFilter {
    private static final String HEADER = "Cache-Control";
    private static final String LONG_CACHE = "public, max-age=31536000, immutable";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String query = request.getQueryString();
        boolean hashedBundle = path.startsWith("/VAADIN/build/");
        boolean versioned = query != null && (query.startsWith("v=") || query.startsWith("v-c="))
                && (path.endsWith(".js") || path.endsWith(".css"));
        return !hashedBundle && !versioned;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        response.setHeader(HEADER, LONG_CACHE);
        // Vaadin menimpa Cache-Control saat mengirim file, jadi penimpaan itu diabaikan.
        chain.doFilter(request, new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                if (!HEADER.equalsIgnoreCase(name)) super.setHeader(name, value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (!HEADER.equalsIgnoreCase(name)) super.addHeader(name, value);
            }

            // Jangan sampai respons gagal ikut tersimpan setahun di browser.
            @Override
            public void setStatus(int status) {
                if (status >= 400) super.setHeader(HEADER, "no-store");
                super.setStatus(status);
            }

            @Override
            public void sendError(int status) throws IOException {
                super.setHeader(HEADER, "no-store");
                super.sendError(status);
            }

            @Override
            public void sendError(int status, String message) throws IOException {
                super.setHeader(HEADER, "no-store");
                super.sendError(status, message);
            }
        });
    }
}
