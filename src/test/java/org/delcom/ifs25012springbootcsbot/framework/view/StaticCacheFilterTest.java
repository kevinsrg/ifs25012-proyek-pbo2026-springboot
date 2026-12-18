package org.delcom.ifs25012springbootcsbot.framework.view;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StaticCacheFilterTest {
    private final StaticCacheFilter filter = new StaticCacheFilter();

    @Test
    void hashedVaadinAssetsKeepLongCacheAfterServletOverridesHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/VAADIN/build/app-a1b2c3.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).setHeader("Cache-Control", "no-cache"));

        assertEquals("public, max-age=31536000, immutable", response.getHeader("Cache-Control"));
    }

    @Test
    void failedAssetResponsesAreNotCached() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/VAADIN/build/missing-a1b2c3.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).setStatus(HttpServletResponse.SC_NOT_FOUND));

        assertEquals("no-store", response.getHeader("Cache-Control"));
    }
}
