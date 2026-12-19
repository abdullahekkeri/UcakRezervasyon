package com.example.ucakrezervasyon;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * SkyWay'in ortak görünümü: renk paleti, yazı tipi ve hazır stiller.
 * Harici CSS dosyası kullanılmaz; tüm stiller JavaFX setStyle() ile satır içi verilir.
 * Bu sınıf sadece görünümle ilgilidir, hiçbir iş kuralı içermez.
 */
public final class Tema {

    private Tema() { }

    // ---- Renk paleti ----
    public static final String LACIVERT = "#101D35";
    public static final String LACIVERT_ACIK = "#1C4E80";
    public static final String TURKUAZ = "#19B8C7";
    public static final String TURKUAZ_KOYU = "#139AA7";
    public static final String ZEMIN = "#F4F7FB";
    public static final String KENARLIK = "#D5DEEA";
    public static final String METIN_IKINCIL = "#68758A";
    public static final String METIN_ACIK = "#CFE8F3";
    public static final String BASARI = "#248A60";
    public static final String HATA = "#D64545";

    public static final String YAZI_TIPI = "-fx-font-family: 'Segoe UI', Arial, sans-serif;";
    public static final String GRADYAN = "linear-gradient(to bottom right, #101D35, #1C4E80 55%, #19B8C7)";

    // ---- Giriş alanları (TextField / PasswordField) ----
    public static final String GIRDI = "-fx-font-size: 14px; -fx-text-fill: #101D35; -fx-prompt-text-fill: #94A3B8;"
            + "-fx-background-color: #F4F7FB; -fx-border-color: #D5DEEA; -fx-border-width: 1.5;"
            + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 14;";
    public static final String GIRDI_ODAK = GIRDI + "-fx-background-color: white; -fx-border-color: #19B8C7;";

    // ---- Butonlar ----
    private static final String BUTON_TABAN = "-fx-font-size: 15px; -fx-font-weight: bold; -fx-cursor: hand;"
            + "-fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 0 22;";
    public static final String BTN_ANA = BUTON_TABAN + "-fx-background-color: #19B8C7; -fx-text-fill: white;";
    public static final String BTN_ANA_UZERINDE = BUTON_TABAN + "-fx-background-color: #139AA7; -fx-text-fill: white;";
    public static final String BTN_IKINCIL = BUTON_TABAN + "-fx-background-color: white; -fx-text-fill: #101D35;"
            + "-fx-border-color: #D5DEEA; -fx-border-width: 1.5;";
    public static final String BTN_IKINCIL_UZERINDE = BUTON_TABAN + "-fx-background-color: #F4F7FB; -fx-text-fill: #101D35;"
            + "-fx-border-color: #19B8C7; -fx-border-width: 1.5;";

    // ---- Kart ve yazılar ----
    public static final String KART = "-fx-background-color: white; -fx-background-radius: 18;"
            + "-fx-effect: dropshadow(three-pass-box, rgba(16,29,53,0.12), 30, 0, 0, 10);";
    public static final String ALAN_ETIKETI = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #68758A;";
    public static final String HATA_KUTUSU = "-fx-font-size: 13px; -fx-text-fill: #B83737; -fx-background-color: #FDECEC;"
            + "-fx-background-radius: 8; -fx-padding: 10 12;";

    // ---- Üst menü (tüm ekranlarda aynı) ----
    private static final String MENU_TABAN = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"
            + "-fx-background-radius: 8; -fx-padding: 8 14;";
    public static final String MENU_LINK = MENU_TABAN + "-fx-background-color: transparent; -fx-text-fill: #C7D2E3;";
    public static final String MENU_LINK_UZERINDE = MENU_TABAN + "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;";
    public static final String MENU_AKTIF = MENU_TABAN + "-fx-background-color: rgba(25,184,199,0.18); -fx-text-fill: #19B8C7;";

    // ---- Açılır seçim kutuları (ComboBox / DatePicker) ----
    public static final String SECIM = "-fx-font-size: 15px; -fx-background-color: #F4F7FB; -fx-border-color: #D5DEEA;"
            + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;";
    public static final String SECIM_ODAK = SECIM + "-fx-background-color: white; -fx-border-color: #19B8C7;";

    // ---- Yuvarlak simge butonu (ör. yer değiştir) ----
    private static final String YUVARLAK_TABAN = "-fx-background-radius: 21; -fx-border-radius: 21; -fx-border-width: 1.5;"
            + "-fx-cursor: hand; -fx-padding: 0;";
    public static final String YUVARLAK_BTN = YUVARLAK_TABAN + "-fx-background-color: white; -fx-border-color: #D5DEEA;";
    public static final String YUVARLAK_BTN_UZERINDE = YUVARLAK_TABAN + "-fx-background-color: #E8F8FA; -fx-border-color: #19B8C7;";

    /** Üst menüdeki bir bağlantı butonunu biçimlendirir. */
    public static void menuLinki(Button b) {
        hover(b, MENU_LINK, MENU_LINK_UZERINDE);
    }

    /** ComboBox veya DatePicker'a ortak görünüm ve odak efekti verir. */
    public static void secimKutusu(Control c) {
        c.setStyle(SECIM);
        c.focusedProperty().addListener((o, eski, odak) -> c.setStyle(odak ? SECIM_ODAK : SECIM));
    }

    /** DatePicker'ı diğer seçim kutularıyla aynı görünüme getirir. */
    public static void tarihSecici(DatePicker d) {
        secimKutusu(d);
        d.getEditor().setStyle("-fx-background-color: transparent; -fx-font-size: 15px; -fx-text-fill: #101D35;"
                + "-fx-prompt-text-fill: #94A3B8; -fx-padding: 0 0 0 10;");
        Runnable okButonu = () -> {
            Node ok = d.lookup(".arrow-button");
            if (ok != null) ok.setStyle("-fx-background-color: transparent; -fx-padding: 0 14 0 8; -fx-cursor: hand;");
        };
        d.skinProperty().addListener((o, eski, yeni) -> okButonu.run());
        okButonu.run();
    }

    /** Fiyatı Türkçe biçimde yazar: 1.500,00 TL */
    public static String fiyat(double tutar) {
        return String.format(Locale.forLanguageTag("tr"), "%,.2f TL", tutar);
    }

    public static String fiyat(BigDecimal tutar) {
        return fiyat(tutar.doubleValue());
    }

    /** Fare üzerine gelince stili değiştirir (CSS :hover yerine). */
    public static void hover(Node n, String normal, String uzerinde) {
        n.setStyle(normal);
        n.hoverProperty().addListener((o, eski, ustunde) -> n.setStyle(ustunde ? uzerinde : normal));
    }

    public static Button anaButon(String yazi) {
        return buton(yazi, BTN_ANA, BTN_ANA_UZERINDE);
    }

    public static Button ikincilButon(String yazi) {
        return buton(yazi, BTN_IKINCIL, BTN_IKINCIL_UZERINDE);
    }

    private static Button buton(String yazi, String normal, String uzerinde) {
        Button b = new Button(yazi);
        b.setPrefHeight(46);
        hover(b, normal, uzerinde);
        return b;
    }

    /** TextField veya PasswordField'a ortak stili ve odak (focus) efektini verir. */
    public static <T extends TextInputControl> T girdi(T alan, String ipucu) {
        alan.setPromptText(ipucu);
        alan.setPrefHeight(44);
        alan.setStyle(GIRDI);
        alan.focusedProperty().addListener((o, eski, odak) -> alan.setStyle(odak ? GIRDI_ODAK : GIRDI));
        return alan;
    }

    /** Üstte küçük etiket, altta giriş alanı. */
    public static VBox alanGrubu(String etiket, Node alan) {
        Label l = new Label(etiket);
        l.setStyle(ALAN_ETIKETI);
        return new VBox(6, l, alan);
    }

    /** Form içinde gösterilen, başta gizli hata kutusu. */
    public static Label hataEtiketi() {
        Label l = new Label();
        l.setStyle(HATA_KUTUSU);
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        hataGizle(l);
        return l;
    }

    public static void hataGoster(Label l, String mesaj) {
        l.setText(mesaj);
        l.setVisible(true);
        l.setManaged(true);
    }

    public static void hataGizle(Label l) {
        l.setVisible(false);
        l.setManaged(false);
    }

    /** Vektörel uçak simgesi (emoji yerine; her bilgisayarda aynı görünür). */
    public static Group ucakIkonu(double olcek, String renk) {
        SVGPath p = new SVGPath();
        p.setContent("M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22"
                + "l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z");
        p.setStyle("-fx-fill: " + renk + ";");
        p.setScaleX(olcek);
        p.setScaleY(olcek);
        p.setRotate(45);
        return new Group(p);
    }

    /** Vektörel onay (tik) simgesi. */
    public static Group onayIkonu(String renk) {
        SVGPath p = new SVGPath();
        p.setContent("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z");
        p.setStyle("-fx-fill: " + renk + ";");
        p.setScaleX(0.75);
        p.setScaleY(0.75);
        return new Group(p);
    }

    /**
     * Ekranı değiştirir. Pencere zaten açıksa mevcut sahnenin içeriğini değiştirir;
     * böylece kullanıcının ayarladığı pencere boyutu korunur.
     */
    public static void ekranaGec(Stage stage, Parent kok) {
        if (stage.getScene() == null) {
            stage.setScene(new Scene(kok, 1024, 768));
        } else {
            stage.getScene().setRoot(kok);
        }
    }

    // ---- Tablolar ----

    /** Tabloya ortak sade görünümü verir: çizgisiz hücreler, açık başlık, turkuaz seçim rengi. */
    public static void tablo(TableView<?> t) {
        t.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-font-size: 14px;"
                + "-fx-table-cell-border-color: transparent; -fx-selection-bar: #E8F8FA; -fx-selection-bar-non-focused: #E8F8FA;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // Sütun başlıkları ilk çizimde oluşur; her yerleşimden sonra satır içi stil verilir
        t.needsLayoutProperty().addListener((o, eski, gerekli) -> {
            if (gerekli) return;
            Node arka = t.lookup(".column-header-background");
            if (arka != null) arka.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10 10 0 0;");
            Node dolgu = t.lookup(".filler");
            if (dolgu != null) dolgu.setStyle("-fx-background-color: transparent;");
            for (Node baslik : t.lookupAll(".column-header"))
                baslik.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 12 0 12 12;");
            for (Node etiket : t.lookupAll(".column-header .label"))
                etiket.setStyle("-fx-text-fill: #68758A; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center-left;");
        });
    }

    /** Tablo satırı stili: alt çizgi; seçiliyse solda turkuaz şerit; fare üzerindeyse hafif gri. */
    public static void satirStili(TableRow<?> satir) {
        if (satir.isEmpty() || satir.getItem() == null) satir.setStyle("-fx-background-color: white;");
        else if (satir.isSelected()) satir.setStyle("-fx-background-color: #EEF2F7, " + TURKUAZ + ", #E8F8FA;"
                + "-fx-background-insets: 0, 0 0 1 0, 0 0 1 4; -fx-cursor: hand;");
        else satir.setStyle("-fx-background-color: #EEF2F7, " + (satir.isHover() ? "#F8FAFC" : "white") + ";"
                + "-fx-background-insets: 0, 0 0 1 0; -fx-cursor: hand;");
    }

    /** Küçük renkli etiket (durum rozeti). */
    public static Label rozet(String yazi, String zemin, String renk) {
        Label l = new Label(yazi);
        l.setStyle("-fx-background-color: " + zemin + "; -fx-text-fill: " + renk + "; -fx-font-size: 12px;"
                + "-fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 4 9;");
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** Başarı mesajı (yeşil kutu); hataGizle ile gizlenir. */
    public static void basariGoster(Label l, String mesaj) {
        l.setText(mesaj);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E7A53; -fx-background-color: #E7F6EF;"
                + "-fx-background-radius: 8; -fx-padding: 10 12;");
        l.setVisible(true);
        l.setManaged(true);
    }

    // ---- Havalimanı gösterimi (sadece metin/görünüm; veriye dokunmaz) ----

    /** "İstanbul (SAW)". Kodu olmayan eski uçuşlarda sadece şehir adı. */
    public static String havalimani(String sehir, String kod) {
        return kod == null ? sehir : sehir + " (" + kod + ")";
    }

    /** "İstanbul (SAW) → Ankara (ESB)" */
    public static String rota(Ucus u) {
        return havalimani(u.getKalkisSehri(), u.getKalkisKodu()) + " → " + havalimani(u.getVarisSehri(), u.getVarisKodu());
    }

    /** Sadece kodlar: "SAW → ESB" (kod yoksa boş metin). */
    public static String kodRotasi(Ucus u) {
        return u.getKalkisKodu() == null || u.getVarisKodu() == null ? "" : u.getKalkisKodu() + " → " + u.getVarisKodu();
    }

    /** Tam havalimanı adları, ipucu (tooltip) için: "Istanbul Sabiha Gökçen … (SAW) → Esenboğa … (ESB)". */
    public static String havalimaniAdlari(Ucus u) {
        Havalimani k = u.getKalkisHavalimani(), v = u.getVarisHavalimani();
        return (k == null ? u.getKalkisSehri() : k.getAd() + " (" + k.getIataKodu() + ")")
                + "  →  " + (v == null ? u.getVarisSehri() : v.getAd() + " (" + v.getIataKodu() + ")");
    }

    /** Küçük turkuaz IATA kodu rozeti. */
    public static Label kodRozeti(String kod) {
        Label l = new Label(kod == null ? "" : kod);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + TURKUAZ_KOYU + ";"
                + "-fx-background-color: #E8F8FA; -fx-background-radius: 6; -fx-padding: 2 6;");
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setVisible(kod != null);
        l.setManaged(kod != null);
        return l;
    }
}
