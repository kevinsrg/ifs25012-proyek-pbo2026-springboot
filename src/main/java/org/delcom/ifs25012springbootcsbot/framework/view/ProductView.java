package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.adapter.presenter.ChatPresenter;
import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.Role;
import org.delcom.ifs25012springbootcsbot.domain.entity.SortOption;
import org.delcom.ifs25012springbootcsbot.domain.entity.User;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IUserRepository;
import org.delcom.ifs25012springbootcsbot.framework.auth.AuthSession;
import org.delcom.ifs25012springbootcsbot.usecase.ProductUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Route(value = "products", layout = MainLayout.class)
@PageTitle("Produk - Asisten Virtual Maju Jaya")
public class ProductView extends VerticalLayout {
    private static final String ALL_CATEGORIES = "Semua Kategori";
    private static final List<String> DEMO_CATEGORIES = List.of(
            "Aksesoris", "Perlengkapan Rumah Tangga", "Alat-Alat Motor");
    private static final Set<String> LEGACY_PRODUCT_IMAGES = Set.of(
            "accessories.svg", "alexandre-christie-black-rose-watch.png",
            "alexandre-christie-black-steel-watch.png", "alexandre-christie-pink-watch.png",
            "backpack.svg", "bag.svg", "batik-shirt.svg", "casio-digital-silver-watch.png",
            "casio-g-shock-black-watch.png", "clothing.svg", "electronics.svg", "general.svg",
            "household.svg", "motor-tools.svg", "plain-t-shirt.svg", "shoes.svg",
            "uniqlo-beige-shirt.png", "uniqlo-striped-shirt.png", "von-dutch-black-shirt.png",
            "von-dutch-navy-shirt.png", "von-dutch-olive-shirt.png", "watch.svg",
            "white-sneaker.svg");
    private static final List<GeneratedProduct> DEMO_PRODUCTS = List.of(
            new GeneratedProduct("Dompet Kartu Kulit", "Aksesoris", 25000,
                    "Dompet kartu kulit sintetis untuk aksesori harian", "/images/products/wallet.jpg"),
            new GeneratedProduct("Kacamata Hitam", "Aksesoris", 42000,
                    "Kacamata hitam bergaya kasual", "/images/products/sunglasses.jpg"),
            new GeneratedProduct("Tas Selempang Wanita", "Aksesoris", 59000,
                    "Tas selempang ringan untuk aktivitas harian", "/images/products/crossbody-bag.jpg"),
            new GeneratedProduct("Lampu Tidur LED", "Perlengkapan Rumah Tangga", 48000,
                    "Lampu tidur LED dengan cahaya hangat", "/images/products/desk-lamp.jpg"),
            new GeneratedProduct("Organizer Dapur", "Perlengkapan Rumah Tangga", 65000,
                    "Organizer serbaguna untuk perlengkapan dapur", "/images/products/storage-shelf.jpg"),
            new GeneratedProduct("Rak Bumbu Dapur", "Perlengkapan Rumah Tangga", 87000,
                    "Rak bumbu untuk menjaga dapur tetap rapi", "/images/products/storage-shelf.jpg"),
            new GeneratedProduct("Kunci L Set Motor", "Alat-Alat Motor", 52000,
                    "Set kunci L untuk perawatan dan perbaikan motor", "/images/products/wrench-set.jpg"),
            new GeneratedProduct("Pompa Angin Mini", "Alat-Alat Motor", 92000,
                    "Pompa angin portabel untuk ban motor", "/images/products/portable-air-pump.jpg"),
            new GeneratedProduct("Sarung Tangan Motor", "Alat-Alat Motor", 38000,
                    "Sarung tangan berkendara dengan grip anti slip", "/images/products/motorcycle-gloves.jpg")
    );
    private static final String[] CLOTHING_IMAGES = {
            "von-dutch-olive-shirt.png",
            "von-dutch-navy-shirt.png",
            "von-dutch-black-shirt.png",
            "uniqlo-beige-shirt.png",
            "uniqlo-striped-shirt.png"
    };
    private static final String[] WATCH_IMAGES = {
            "alexandre-christie-black-rose-watch.png",
            "alexandre-christie-pink-watch.png",
            "alexandre-christie-black-steel-watch.png",
            "casio-digital-silver-watch.png",
            "casio-g-shock-black-watch.png"
    };
    private final ProductUseCase products;
    private final ChatPresenter presenter;
    private final Grid<Product> grid = new Grid<>();
    private final TextField search = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ComboBox<SortOption> sort = new ComboBox<>();
    private boolean admin;

    public ProductView(ProductUseCase products, ChatPresenter presenter, IUserRepository users) {
        getElement().setAttribute("role", "main");
        this.products = products;
        this.presenter = presenter;
        User user = AuthSession.currentUser(users);
        if (user == null) return;
        admin = user.role() == Role.ADMIN;
        setSizeFull();

        search.setPlaceholder("Cari nama / kategori...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        categoryFilter.setWidth("220px");
        categoryFilter.setAllowCustomValue(false);
        refreshCategories();
        categoryFilter.addValueChangeListener(e -> refresh());
        sort.setItems(SortOption.values());
        sort.setValue(SortOption.NAME_ASC);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());
        HorizontalLayout toolbar = new HorizontalLayout(
                search, categoryFilter, sort, new Button("Muat ulang", e -> refresh()));
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        if (admin) {
            Button add = new Button("Tambah Produk", VaadinIcon.PLUS.create(), e -> openForm(null));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Button generate = new Button("Generate Produk Acak", VaadinIcon.RANDOM.create(),
                    e -> generateRandomProducts());
            toolbar.add(add, generate);
        }

        grid.addColumn(Product::id).setHeader("ID").setSortable(true).setWidth("80px").setFlexGrow(0);
        grid.addComponentColumn(this::thumb).setHeader("Gambar").setWidth("100px").setFlexGrow(0);
        grid.addColumn(Product::name).setHeader("Nama").setSortable(true);
        grid.addComponentColumn(this::categoryBadge).setHeader("Kategori")
                .setComparator(Product::category).setSortable(true);
        grid.addColumn(p -> presenter.rupiah(p.price())).setHeader("Harga")
                .setComparator(Comparator.comparingLong(Product::price));
        grid.addComponentColumn(this::stockBadge).setHeader("Stok")
                .setComparator(Comparator.comparingInt(Product::stock));
        if (admin) grid.addComponentColumn(this::actions).setHeader("Aksi").setWidth("200px").setFlexGrow(0);
        add(new H1("Produk"), toolbar, grid);
        setFlexGrow(1, grid);
        refresh();
    }

    private void refresh() {
        String category = categoryFilter.getValue();
        grid.setItems(products.search(search.getValue(),
                ALL_CATEGORIES.equals(category) ? null : category, sort.getValue()));
    }

    private void refreshCategories() {
        String selected = categoryFilter.getValue();
        List<String> available = products.search("", null).stream()
                .map(Product::category)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        List<String> options = new ArrayList<>();
        options.add(ALL_CATEGORIES);
        options.addAll(available);
        categoryFilter.setItems(options);
        categoryFilter.setValue(options.contains(selected) ? selected : ALL_CATEGORIES);
    }

    private Component categoryBadge(Product product) {
        Span badge = new Span(product.category());
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add("contrast");
        return badge;
    }

    private void generateRandomProducts() {
        int count = 3;
        List<GeneratedProduct> candidates = new ArrayList<>(DEMO_PRODUCTS);
        Collections.shuffle(candidates);
        List<GeneratedProduct> selected = new ArrayList<>();
        for (String category : DEMO_CATEGORIES) {
            candidates.stream()
                    .filter(product -> product.category().equals(category))
                    .findFirst()
                    .ifPresent(selected::add);
        }
        for (GeneratedProduct candidate : candidates) {
            if (selected.size() >= count) break;
            if (!selected.contains(candidate)) selected.add(candidate);
        }

        Set<String> existingNames = new HashSet<>();
        products.search("", null).stream()
                .map(product -> product.name().toLowerCase(Locale.ROOT))
                .forEach(existingNames::add);
        int added = 0;
        try {
            for (GeneratedProduct product : selected) {
                String name = uniqueName(product.name(), existingNames);
                int stock = ThreadLocalRandom.current().nextInt(0, 31);
                long price = product.price() + ThreadLocalRandom.current().nextLong(-10000, 10001);
                products.add(name, product.category(), price, stock, product.description(), product.imagePath());
                added++;
            }
        } catch (DomainException ex) {
            refreshCategories();
            refresh();
            Dialogs.toast(added == 0 ? ex.getMessage()
                    : added + " produk berhasil ditambahkan sebelum terjadi kesalahan: " + ex.getMessage());
            return;
        }
        search.clear();
        categoryFilter.setValue(ALL_CATEGORIES);
        refreshCategories();
        refresh();
        Dialogs.toast(added + " produk acak berhasil ditambahkan");
    }

    private String uniqueName(String baseName, Set<String> existingNames) {
        String name = baseName;
        int suffix = 2;
        while (!existingNames.add(name.toLowerCase(Locale.ROOT))) {
            name = baseName + " " + suffix++;
        }
        return name;
    }

    private Component thumb(Product p) {
        String url = imageUrl(p);
        Image img = new Image(url, p.name());
        img.setWidth("56px");
        img.setHeight("56px");
        img.getStyle().set("object-fit", "cover").set("border-radius", "8px");
        img.getStyle().set("cursor", "pointer");
        img.addClickListener(e -> ImagePreviewDialog.open(url));
        return img;
    }

    private String imageUrl(Product product) {
        String imagePath = product.imagePath();
        if (imagePath == null || imagePath.isBlank()) return defaultImage(product);
        String value = imagePath.trim();
        if (value.startsWith("http://") || value.startsWith("https://")) return value;
        String normalized = value.startsWith("/") ? value.substring(1) : value;
        if (normalized.startsWith("uploads/")) return "/" + normalized;
        if (normalized.startsWith("images/products/")) {
            String filename = normalized.substring("images/products/".length());
            if (LEGACY_PRODUCT_IMAGES.contains(filename)) return defaultImage(product);
            return "/" + normalized;
        }
        if (value.startsWith("/")) return value;
        if (normalized.startsWith("images/")) return "/" + normalized;
        return "/uploads/" + value;
    }

    private String defaultImage(Product product) {
        String productName = product.name() == null ? "" : product.name().trim().toLowerCase(Locale.ROOT);
        String productImage = switch (productName) {
            case "jam tangan digital" -> "digital-watch.jpg";
            case "dompet kartu kulit", "dompet kartu minimalis", "gantungan kunci kulit" -> "wallet.jpg";
            case "kacamata hitam", "kacamata hitam polarized" -> "sunglasses.jpg";
            case "tas selempang wanita" -> "crossbody-bag.jpg";
            case "lampu meja led", "lampu tidur led" -> "desk-lamp.jpg";
            case "rak serbaguna minimalis", "organizer dapur" -> "storage-shelf.jpg";
            case "set alat makan 24 pcs", "rak bumbu dapur" -> "cutlery-set.jpg";
            case "botol minum stainless 750ml" -> "stainless-bottle.jpg";
            case "kunci pas set 8-19mm", "kunci l set motor" -> "wrench-set.jpg";
            case "pompa angin portable", "pompa angin mini" -> "portable-air-pump.jpg";
            case "sarung tangan motor", "sarung tangan motor anti slip" -> "motorcycle-gloves.jpg";
            case "helm half face sni" -> "motorcycle-helmet.jpg";
            case "kaos polos cotton" -> "plain-cotton-tshirt.jpg";
            case "kemeja batik pria" -> "batik-shirt.jpg";
            case "kaos grafis unisex" -> "graphic-tshirt.png";
            case "kemeja kasual lengan pendek" -> "casual-shirt.jpg";
            case "earphone bluetooth tws" -> "bluetooth-earbuds.jpg";
            case "power bank 10000mah" -> "power-bank.jpg";
            case "keyboard mechanical rgb" -> "mechanical-keyboard.jpg";
            case "mouse wireless 2.4ghz" -> "wireless-mouse.jpg";
            case "sepatu sneakers putih" -> "white-sneakers.jpg";
            case "tas ransel laptop" -> "laptop-backpack.jpg";
            default -> null;
        };
        if (productImage != null) return "/images/products/" + productImage;

        String category = product.category() == null ? "" : product.category().trim().toLowerCase(Locale.ROOT);
        String image = switch (category) {
            case "aksesoris", "jam tangan" -> "wallet.jpg";
            case "perlengkapan rumah tangga" -> "desk-lamp.jpg";
            case "alat-alat motor" -> "wrench-set.jpg";
            case "pakaian" -> "plain-cotton-tshirt.jpg";
            case "elektronik" -> "bluetooth-earbuds.jpg";
            case "sepatu" -> "white-sneakers.jpg";
            case "tas" -> "laptop-backpack.jpg";
            default -> "storage-shelf.jpg";
        };
        return "/images/products/" + image;
    }

    private Component stockBadge(Product product) {
        int stock = product.stock();
        Span badge = new Span(stock == 0 ? "Habis" : Integer.toString(stock));
        badge.getElement().getThemeList().add("badge");
        if (stock == 0) {
            badge.getElement().getThemeList().add("error");
        } else if (stock >= 10) {
            badge.getElement().getThemeList().add("success");
        } else {
            badge.addClassName("stock-warning");
        }
        return badge;
    }

    private Component actions(Product p) {
        Button edit = new Button("Edit", VaadinIcon.EDIT.create(), e -> openForm(p));
        Button del = new Button("Hapus", VaadinIcon.TRASH.create(), e -> confirmDelete(p));
        del.addThemeVariants(ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(edit, del);
    }

    private void confirmDelete(Product p) {
        Button yes = new Button("Hapus");
        yes.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button no = new Button("Batal");
        Dialog d = Dialogs.create("Konfirmasi Hapus", new Span("Hapus produk \"" + p.name() + "\"?"), no, yes);
        no.addClickListener(e -> d.close());
        yes.addClickListener(e -> {
            try {
                products.delete(p.id());
                Dialogs.toast("Produk dihapus");
                d.close();
                refreshCategories();
                refresh();
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        });
        d.open();
    }

    private void openForm(Product existing) {
        TextField name = new TextField("Nama Produk");
        TextField category = new TextField("Kategori");
        NumberField price = new NumberField("Harga (Rp)");
        IntegerField stock = new IntegerField("Stok");
        TextField image = new TextField("URL/path Gambar");
        image.setPlaceholder("https://... atau /uploads/gambar.png");
        TextArea desc = new TextArea("Deskripsi (opsional)");
        price.setMin(1);
        price.setStep(1);
        stock.setMin(0);
        if (existing != null) {
            name.setValue(existing.name());
            category.setValue(existing.category());
            price.setValue((double) existing.price());
            stock.setValue(existing.stock());
            image.setValue(existing.imagePath() == null ? "" : existing.imagePath());
            desc.setValue(existing.description() == null ? "" : existing.description());
        }
        VerticalLayout body = new VerticalLayout(name, category, price, stock, image, desc);
        body.setPadding(false);
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Batal");
        Dialog d = Dialogs.create(existing == null ? "Tambah Produk" : "Ubah Produk", body, cancel, save);
        cancel.addClickListener(e -> d.close());
        save.addClickListener(e -> {
            try {
                if (price.getValue() == null || stock.getValue() == null)
                    throw new ValidationException("Harga dan stok wajib diisi");
                long pr = Math.round(price.getValue());
                String imagePath = image.getValue().isBlank() ? null : image.getValue().trim();
                if (existing == null)
                    products.add(name.getValue(), category.getValue(), pr, stock.getValue(), desc.getValue(), imagePath);
                else
                    products.update(existing.id(), name.getValue(), category.getValue(), pr, stock.getValue(), desc.getValue(), imagePath);
                Dialogs.toast("Produk disimpan");
                d.close();
                refreshCategories();
                refresh();
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        });
        d.open();
    }

    private record GeneratedProduct(String name, String category, long price,
                                    String description, String imagePath) {}
}
