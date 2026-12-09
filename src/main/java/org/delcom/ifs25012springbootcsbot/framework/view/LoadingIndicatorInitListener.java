package org.delcom.ifs25012springbootcsbot.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global indikator loading Vaadin (delay responsif). */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> {
            var c = e.getUI().getLoadingIndicatorConfiguration();
            c.setFirstDelay(150);
            c.setSecondDelay(600);
            c.setThirdDelay(1500);
        });
    }
}