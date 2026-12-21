package org.delcom.ifs25012springbootcsbot;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.shared.ui.LoadMode;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet(value = Lumo.STYLESHEET, loadMode = LoadMode.INLINE)
@StyleSheet(value = "styles.css", loadMode = LoadMode.INLINE)
@Meta(name = "description", content = "Asisten virtual Toko Maju Jaya: tanya produk, harga, dan stok lewat obrolan.")
@PWA(name = "CS Bot Toko", shortName = "CS Bot", iconPath = "icons/icon.png")
@Push // dipakai ChatView agar jawaban AI (async) langsung tampil di browser
public class App implements AppShellConfigurator {
    public static void main(String[] args) throws Exception {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}
