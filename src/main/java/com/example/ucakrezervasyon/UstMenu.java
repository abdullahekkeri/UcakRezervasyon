package com.example.ucakrezervasyon;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Tüm ekranlarda kullanılan ortak üst menü.
 * FXML içinde doğrudan kullanılabilir:  <UstMenu aktif="ara"/>
 * aktif: "ara" (Uçuş Ara), "hesabim" (Rezervasyonlarım) veya "admin" (Admin Paneli)
 * Sadece ekranlar arası geçiş yapar; iş kuralı içermez.
 */
public class UstMenu extends HBox {

    private final Button btnAra = new Button("Uçuş Ara");
    private final Button btnRezervasyonlarim = new Button("Rezervasyonlarım");
    private Button btnAdmin; // sadece admin girişinde oluşturulur
    private String aktif = "";

    public UstMenu() {
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(6);
        setMinHeight(64);
        setPrefHeight(64);
        setStyle("-fx-background-color: " + Tema.LACIVERT + "; -fx-padding: 0 28 0 32;");

        Label logo = new Label("SkyWay");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        HBox logoKutusu = new HBox(10, Tema.ucakIkonu(1.1, Tema.TURKUAZ), logo);
        logoKutusu.setAlignment(Pos.CENTER_LEFT);

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        btnAra.setOnAction(e -> fxmlAc("/fxml/ana-ekran.fxml"));
        btnRezervasyonlarim.setOnAction(e -> fxmlAc("/fxml/hesabim-ekran.fxml"));
        btnAra.hoverProperty().addListener((o, eski, yeni) -> menuStilleri());
        btnRezervasyonlarim.hoverProperty().addListener((o, eski, yeni) -> menuStilleri());
        menuStilleri();
        getChildren().addAll(logoKutusu, bosluk, btnAra, btnRezervasyonlarim);

        Kullanici k = RezervasyonYonetici.getInstance().getAktif();
        if (k != null && k.isAdmin()) {
            btnAdmin = new Button("Admin Paneli");
            btnAdmin.setOnAction(e -> Ekranlar.admin(sahne()));
            btnAdmin.hoverProperty().addListener((o, eski, yeni) -> menuStilleri());
            menuStilleri();
            getChildren().add(btnAdmin);
        }

        Region ayrac = new Region();
        ayrac.setMinWidth(1);
        ayrac.setPrefWidth(1);
        ayrac.setMaxWidth(1);
        ayrac.setPrefHeight(28);
        ayrac.setMaxHeight(28);
        ayrac.setStyle("-fx-background-color: rgba(255,255,255,0.18);");
        HBox.setMargin(ayrac, new Insets(0, 10, 0, 10));

        Label basHarf = new Label(k == null ? "?" : basHarfler(k.getAdSoyad()));
        basHarf.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        StackPane avatar = new StackPane(basHarf);
        avatar.setMinSize(34, 34);
        avatar.setMaxSize(34, 34);
        avatar.setStyle("-fx-background-color: " + Tema.TURKUAZ + "; -fx-background-radius: 17;");

        Label ad = new Label(k == null ? "" : k.getAdSoyad());
        ad.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 0 6 0 4;");

        Button btnCikis = new Button("Çıkış");
        Tema.menuLinki(btnCikis);
        btnCikis.setOnAction(e -> {
            RezervasyonYonetici.getInstance().cikisYap();
            Ekranlar.giris(sahne());
        });

        getChildren().addAll(ayrac, avatar, ad, btnCikis);
    }

    /** Hangi menü öğesinin vurgulanacağı: "ara" veya "hesabim". */
    public void setAktif(String aktif) {
        this.aktif = aktif;
        menuStilleri();
    }

    // Aktif sayfa vurgulu; diğerleri fare üzerine gelince açılır
    private void menuStilleri() {
        btnAra.setStyle("ara".equals(aktif) ? Tema.MENU_AKTIF
                : btnAra.isHover() ? Tema.MENU_LINK_UZERINDE : Tema.MENU_LINK);
        btnRezervasyonlarim.setStyle("hesabim".equals(aktif) ? Tema.MENU_AKTIF
                : btnRezervasyonlarim.isHover() ? Tema.MENU_LINK_UZERINDE : Tema.MENU_LINK);
        if (btnAdmin != null) btnAdmin.setStyle("admin".equals(aktif) ? Tema.MENU_AKTIF
                : btnAdmin.isHover() ? Tema.MENU_LINK_UZERINDE : Tema.MENU_LINK);
    }

    public String getAktif() {
        return aktif;
    }

    private Stage sahne() {
        return (Stage) getScene().getWindow();
    }

    private void fxmlAc(String yol) {
        try {
            Parent kok = FXMLLoader.load(getClass().getResource(yol));
            Tema.ekranaGec(sahne(), kok);
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Ekran açılamadı.").showAndWait();
        }
    }

    static String basHarfler(String adSoyad) {
        StringBuilder s = new StringBuilder();
        for (String parca : adSoyad.trim().split("\\s+")) {
            if (!parca.isEmpty() && s.length() < 2) s.append(parca.charAt(0));
        }
        return s.length() == 0 ? "?" : s.toString().toUpperCase(Locale.forLanguageTag("tr"));
    }
}
