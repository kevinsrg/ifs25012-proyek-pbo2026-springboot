package org.delcom.ifs25012springbootcsbot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Pengaturan bahasa dokumen dan indikator koneksi Vaadin. */
@Component
public class PageMetaInitListener implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> e.getUI().getPage().executeJs(
                "document.documentElement.lang = 'id';"
                    + "if (!document.title.trim()) document.title = 'Asisten Virtual Maju Jaya';"
                        + "customElements.whenDefined('vaadin-connection-indicator').then(() =>"
                        + " document.querySelector('vaadin-connection-indicator')"
                        + "?.setAttribute('aria-live', 'polite'))"));
    }
}
