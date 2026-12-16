package org.delcom.ifs25012springbootcsbot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Meta description (SEO) dan landmark untuk indikator koneksi Vaadin (aksesibilitas). */
@Component
public class PageMetaInitListener implements VaadinServiceInitListener {
    private static final String DESCRIPTION =
            "Asisten virtual Toko Maju Jaya: tanya produk, harga, dan stok lewat obrolan.";

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> response.getDocument().head()
                .appendElement("meta")
                .attr("name", "description")
                .attr("content", DESCRIPTION));
        // Indikator koneksi berada di luar <main>; tandai sebagai live region.
        event.getSource().addUIInitListener(e -> e.getUI().getPage().executeJs(
                "customElements.whenDefined('vaadin-connection-indicator').then(() =>"
                        + " document.querySelector('vaadin-connection-indicator')"
                        + "?.setAttribute('aria-live', 'polite'))"));
    }
}
