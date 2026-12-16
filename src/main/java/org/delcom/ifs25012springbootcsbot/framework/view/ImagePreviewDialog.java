package org.delcom.ifs25012springbootcsbot.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal pratinjau gambar: klik gambar untuk toggle zoom 1.0x / 1.8x, atau pakai tombol kontrol. */
public final class ImagePreviewDialog {
    private ImagePreviewDialog() {}

    public static void open(String url) {
        double[] zoom = {1.0};
        Image img = new Image(url, "gambar");
        img.getStyle().set("cursor", "zoom-in").set("max-width", "none");
        Div box = new Div(img);
        box.getStyle().set("overflow", "auto").set("max-height", "60vh");
        Runnable apply = () -> img.setWidth(Math.round(zoom[0] * 100) + "%");
        apply.run();
        img.addClickListener(e -> { zoom[0] = zoom[0] > 1.0 ? 1.0 : 1.8; apply.run(); });
        Button smaller = new Button("Perkecil", e -> { zoom[0] = Math.max(1.0, zoom[0] - 0.4); apply.run(); });
        Button bigger = new Button("Perbesar", e -> { zoom[0] = Math.min(3.0, zoom[0] + 0.4); apply.run(); });
        Button close = new Button("Tutup");
        Dialog d = Dialogs.create("Pratinjau Gambar", box, smaller, bigger, close);
        close.addClickListener(e -> d.close());
        d.open();
    }
}
