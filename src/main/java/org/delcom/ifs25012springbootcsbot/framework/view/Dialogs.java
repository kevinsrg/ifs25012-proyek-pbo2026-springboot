package org.delcom.ifs25012springbootcsbot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;

/** Pembuat dialog seragam: header biru #2563EB, footer abu #F3F4F6 dengan tombol di kanan. */
final class Dialogs {
    private Dialogs() {}

    static Dialog create(String title, Component body, Component... actions) {
        Dialog d = new Dialog();
        d.setWidth("min(520px, 95vw)");
        Div header = new Div();
        header.setText(title);
        header.getStyle().set("background", "#2563EB").set("color", "white").set("padding", "12px 16px")
                .set("font-weight", "600").set("width", "100%").set("box-sizing", "border-box");
        d.getHeader().add(header);
        d.add(body);
        Div footer = new Div(actions);
        footer.getStyle().set("display", "flex").set("justify-content", "flex-end").set("gap", "8px")
                .set("background", "#F3F4F6").set("border-top", "1px solid #E5E7EB").set("padding", "10px 16px")
                .set("width", "100%").set("box-sizing", "border-box");
        d.getFooter().add(footer);
        return d;
    }

    static void toast(String message) {
        Notification.show(message, 3500, Notification.Position.TOP_END);
    }
}
