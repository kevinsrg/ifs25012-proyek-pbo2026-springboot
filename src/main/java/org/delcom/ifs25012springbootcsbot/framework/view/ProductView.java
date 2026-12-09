package org.delcom.ifs25012springbootcsbot.framework.view;

import org.delcom.ifs25012springbootcsbot.adapter.presenter.ChatPresenter;
import org.delcom.ifs25012springbootcsbot.adapter.storage.FileStorage;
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
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Comparator;
import java.util.Locale;

@Route(value = "products", layout = MainLayout.class)
@PageTitle("Produk")
public class ProductView extends VerticalLayout {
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
    private final FileStorage storage;
    private final Grid<Product> grid = new Grid<>();
    private final TextField search = new TextField();
    private final ComboBox<SortOption> sort = new ComboBox<>();
    private boolean admin;

    public ProductView(ProductUseCase products, ChatPresenter presenter, FileStorage storage, IUserRepository users) {
        this.products = products;
        this.presenter = presenter;
        this.storage = storage;
        User user = AuthSession.currentUser(users);
        if (user == null) return;
        admin = user.role() == Role.ADMIN;
        setSizeFull();

        search.setPlaceholder("Cari nama / kategori...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        sort.setItems(SortOption.values());
        sort.setValue(SortOption.NAME_ASC);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());
        HorizontalLayout toolbar = new HorizontalLayout(search, sort, new Button("Muat ulang", e -> refresh()));
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        if (admin) {
            Button add = new Button("Tambah produk", VaadinIcon.PLUS.create(), e -> openForm(null));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            toolbar.add(add);
        }

        grid.addColumn(Product::id).setHeader("ID").setSortable(true).setWidth("80px").setFlexGrow(0);
        grid.addComponentColumn(this::thumb).setHeader("Gambar").setWidth("100px").setFlexGrow(0);
        grid.addColumn(Product::name).setHeader("Nama").setSortable(true);
        grid.addColumn(Product::category).setHeader("Kategori").setSortable(true);
        grid.addColumn(p -> presenter.rupiah(p.price())).setHeader("Harga")
                .setComparator(Comparator.comparingLong(Product::price));
        grid.addColumn(p -> presenter.stock(p.stock())).setHeader("Stok")
                .setComparator(Comparator.comparingInt(Product::stock));
        if (admin) grid.addComponentColumn(this::actions).setHeader("Aksi").setWidth("140px").setFlexGrow(0);
        add(toolbar, grid);
        setFlexGrow(1, grid);
        refresh();
    }

    private void refresh() { grid.setItems(products.search(search.getValue(), sort.getValue())); }

    private Component thumb(Product p) {
        String url = p.imagePath() == null || p.imagePath().isBlank()
                ? defaultImage(p)
                : "/uploads/" + p.imagePath();
        Image img = new Image(url, p.name());
        img.setWidth("56px");
        img.setHeight("56px");
        img.getStyle().set("object-fit", "cover").set("border-radius", "8px");
        img.getStyle().set("cursor", "pointer");
        img.addClickListener(e -> ImagePreviewDialog.open(url));
        return img;
    }

    private String defaultImage(Product product) {
        String category = product.category() == null ? "" : product.category().trim().toLowerCase(Locale.ROOT);
        String[] categoryImages = switch (category) {
            case "pakaian" -> CLOTHING_IMAGES;
            case "aksesoris", "jam tangan" -> WATCH_IMAGES;
            default -> null;
        };
        if (categoryImages != null) {
            int imageIndex = Math.floorMod(product.id() == null ? 0 : product.id() - 1, categoryImages.length);
            return "/images/products/" + categoryImages[imageIndex];
        }
        String image = switch (category) {
            case "sepatu" -> "shoes";
            case "tas" -> "bag";
            default -> "general";
        };
        return "/images/products/" + image + ".svg";
    }

    private Component actions(Product p) {
        Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(p));
        Button del = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(p));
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
                refresh();
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        });
        d.open();
    }

    private void openForm(Product existing) {
        TextField name = new TextField("Nama");
        TextField category = new TextField("Kategori");
        NumberField price = new NumberField("Harga (Rp)");
        IntegerField stock = new IntegerField("Stok");
        TextArea desc = new TextArea("Deskripsi");
        String[] uploaded = {null};
        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            try {
                uploaded[0] = storage.save(meta.fileName(), data);
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        }));
        upload.setMaxFiles(1);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        if (existing != null) {
            name.setValue(existing.name());
            category.setValue(existing.category());
            price.setValue((double) existing.price());
            stock.setValue(existing.stock());
            desc.setValue(existing.description() == null ? "" : existing.description());
        }
        VerticalLayout body = new VerticalLayout(name, category, price, stock, desc, new Span("Gambar (opsional)"), upload);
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
                if (existing == null) products.add(name.getValue(), category.getValue(), pr, stock.getValue(), desc.getValue(), uploaded[0]);
                else products.update(existing.id(), name.getValue(), category.getValue(), pr, stock.getValue(), desc.getValue(), uploaded[0]);
                Dialogs.toast("Produk disimpan");
                d.close();
                refresh();
            } catch (DomainException ex) {
                Dialogs.toast(ex.getMessage());
            }
        });
        d.open();
    }
}
