package com.example.ucakrezervasyon;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

public class Ekranlar {

    private static final String ANA_BUTON = "-fx-background-color: #19B8C7; -fx-text-fill: white;"
            + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 11 22; -fx-cursor: hand;";
    private static final String SIL_BUTON = ANA_BUTON + "-fx-background-color: #D64545;";
    private static final String KUTU = "-fx-font-size: 14px; -fx-background-color: #F4F7FB;"
            + "-fx-border-color: #D5DEEA; -fx-border-radius: 8; -fx-background-radius: 8; -fx-pref-height: 40;";

    public static void giris(Stage stage) {
        RezervasyonYonetici y = RezervasyonYonetici.getInstance();
        TextField kullanici = Tema.girdi(new TextField(), "Kullanıcı adınızı girin");
        PasswordField sifre = Tema.girdi(new PasswordField(), "Şifrenizi girin");
        Label hata = Tema.hataEtiketi();
        kullanici.textProperty().addListener((o, eski, yeni) -> Tema.hataGizle(hata));
        sifre.textProperty().addListener((o, eski, yeni) -> Tema.hataGizle(hata));

        Button girisBtn = Tema.anaButon("Giriş Yap");
        girisBtn.setDefaultButton(true);
        girisBtn.setOnAction(e -> {
            if (!y.girisYap(kullanici.getText().trim(), sifre.getText())) {
                Tema.hataGoster(hata, "Kullanıcı adı veya şifre yanlış. Hesabınız yoksa önce kayıt olun.");
            } else if (y.getAktif().isAdmin()) {
                admin(stage);
            } else {
                anaEkran(stage);
            }
        });

        Button kayitBtn = Tema.ikincilButon("Yeni hesap oluştur");
        kayitBtn.setOnAction(e -> kayit(stage));

        girisBtn.setMaxWidth(Double.MAX_VALUE);
        kayitBtn.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(18,
                formBasligi("Giriş Yap", "Hoş geldin! Uçuşuna devam etmek için giriş yap."),
                Tema.alanGrubu("KULLANICI ADI", kullanici),
                Tema.alanGrubu("ŞİFRE", sifre),
                hata, girisBtn, veyaAyirici(), kayitBtn);

        bolunmusEkran(stage, form, "Türkiye'nin her köşesine tek tıkla uç.",
                "Uçuşunu ara, koltuğunu uçak haritasından seç ve biletini saniyeler içinde al.");
    }

    // ---- Giriş ve kayıt ekranlarının ortak görsel parçaları ----

    /** Solda marka paneli, sağda ortalanmış form kartı. Pencere küçülürse form kaydırılabilir. */
    private static void bolunmusEkran(Stage stage, VBox form, String manset, String aciklama) {
        form.setPadding(new Insets(40, 42, 40, 42));
        form.setMaxSize(440, Region.USE_PREF_SIZE);
        form.setStyle(Tema.KART);

        StackPane sag = new StackPane(form);
        sag.setPadding(new Insets(30));
        sag.setMinHeight(Region.USE_PREF_SIZE);
        sag.setStyle("-fx-background-color: " + Tema.ZEMIN + ";");

        ScrollPane kaydirma = new ScrollPane(sag);
        kaydirma.setFitToWidth(true);
        kaydirma.setFitToHeight(true);
        kaydirma.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        kaydirma.setStyle("-fx-background: " + Tema.ZEMIN + "; -fx-background-color: " + Tema.ZEMIN + ";"
                + "-fx-padding: 0; -fx-background-insets: 0;");
        HBox.setHgrow(kaydirma, Priority.ALWAYS);

        HBox kok = new HBox(markaPaneli(manset, aciklama), kaydirma);
        kok.setStyle(Tema.YAZI_TIPI);
        Tema.ekranaGec(stage, kok);
    }

    private static VBox formBasligi(String baslik, String alt) {
        Label b = new Label(baslik);
        b.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
        Label a = new Label(alt);
        a.setWrapText(true);
        a.setStyle("-fx-font-size: 14px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");
        VBox v = new VBox(6, b, a);
        v.setPadding(new Insets(0, 0, 8, 0));
        return v;
    }

    private static HBox veyaAyirici() {
        Label veya = new Label("veya");
        veya.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        Separator solCizgi = new Separator(), sagCizgi = new Separator();
        HBox.setHgrow(solCizgi, Priority.ALWAYS);
        HBox.setHgrow(sagCizgi, Priority.ALWAYS);
        HBox ayirici = new HBox(12, solCizgi, veya, sagCizgi);
        ayirici.setAlignment(Pos.CENTER);
        return ayirici;
    }

    /** Giriş ve kayıt ekranlarının solundaki tanıtım paneli (sadece görsel). */
    private static Region markaPaneli(String mansetYazi, String aciklamaYazi) {
        Label logo = new Label("SkyWay");
        logo.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox logoSatiri = new HBox(12, Tema.ucakIkonu(1.5, Tema.TURKUAZ), logo);
        logoSatiri.setAlignment(Pos.CENTER_LEFT);

        Label manset = new Label(mansetYazi);
        manset.setWrapText(true);
        manset.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label aciklama = new Label(aciklamaYazi);
        aciklama.setWrapText(true);
        aciklama.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Tema.METIN_ACIK + ";");

        VBox ozellikler = new VBox(14,
                ozellik("Koltuğunu uçak haritasından seç"),
                ozellik("PNR kodu ile anında elektronik bilet"),
                ozellik("Tüm rezervasyonların tek ekranda"));

        Region bosluk = new Region();
        VBox.setVgrow(bosluk, Priority.ALWAYS);
        Label telif = new Label("© " + LocalDate.now().getYear() + " SkyWay Havayolları");
        telif.setStyle("-fx-font-size: 12px; -fx-text-fill: #8FB3C9;");

        VBox icerik = new VBox(logoSatiri, bosluk, manset, aciklama, ozellikler, telif);
        VBox.setMargin(manset, new Insets(0, 0, 14, 0));
        VBox.setMargin(aciklama, new Insets(0, 0, 30, 0));
        VBox.setMargin(ozellikler, new Insets(0, 0, 60, 0));

        // Arka planda büyük, soluk uçak silueti
        Node siluet = Tema.ucakIkonu(12, "white");
        siluet.setOpacity(0.06);
        siluet.setMouseTransparent(true);
        StackPane.setAlignment(siluet, Pos.TOP_RIGHT);
        StackPane.setMargin(siluet, new Insets(40, -60, 0, 0));

        StackPane panel = new StackPane(siluet, icerik);
        panel.setPadding(new Insets(48, 52, 40, 52));
        panel.setPrefWidth(460);
        panel.setMinWidth(380);
        panel.setStyle("-fx-background-color: " + Tema.GRADYAN + ";");
        Rectangle kirp = new Rectangle();
        kirp.widthProperty().bind(panel.widthProperty());
        kirp.heightProperty().bind(panel.heightProperty());
        panel.setClip(kirp);
        return panel;
    }

    private static HBox ozellik(String yazi) {
        StackPane daire = new StackPane(Tema.onayIkonu("white"));
        daire.setMinSize(28, 28);
        daire.setMaxSize(28, 28);
        daire.setStyle("-fx-background-color: rgba(25,184,199,0.85); -fx-background-radius: 14;");
        Label l = new Label(yazi);
        l.setStyle("-fx-font-size: 15px; -fx-text-fill: white;");
        HBox h = new HBox(12, daire, l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static void kayit(Stage stage) {
        TextField adSoyad = Tema.girdi(new TextField(), "Örn. Ayşe Yılmaz");
        TextField kullanici = Tema.girdi(new TextField(), "Kullanıcı adı");
        PasswordField sifre = Tema.girdi(new PasswordField(), "En az 4 karakter");
        TextField eposta = Tema.girdi(new TextField(), "ornek@mail.com");
        TextField telefon = Tema.girdi(new TextField(), "05XXXXXXXXX");
        // Telefona sadece rakam yazılabilir, en fazla 11 hane (kontrol yine kayitOl() içinde yapılır)
        telefon.setTextFormatter(new TextFormatter<String>(d -> d.getControlNewText().matches("\\d{0,11}") ? d : null));

        Label hata = Tema.hataEtiketi();
        for (TextField t : new TextField[]{adSoyad, kullanici, sifre, eposta, telefon}) {
            t.textProperty().addListener((o, eski, yeni) -> Tema.hataGizle(hata));
        }

        Button kaydet = Tema.anaButon("Kaydı Tamamla");
        kaydet.setDefaultButton(true);
        kaydet.setOnAction(e -> {
            try {
                RezervasyonYonetici.getInstance().kayitOl(kullanici.getText().trim(), sifre.getText(),
                        adSoyad.getText().trim(), eposta.getText().trim(), telefon.getText().trim());
                mesaj("Kayıt başarılı, şimdi giriş yapabilirsiniz.");
                giris(stage);
            } catch (IllegalArgumentException ex) {
                Tema.hataGoster(hata, ex.getMessage());
            }
        });

        Button geri = Tema.ikincilButon("Zaten hesabım var, giriş yap");
        geri.setOnAction(e -> giris(stage));
        kaydet.setMaxWidth(Double.MAX_VALUE);
        geri.setMaxWidth(Double.MAX_VALUE);

        // Kullanıcı adı ve şifre yan yana, iki eşit sütun
        GridPane ikiSutun = new GridPane();
        ikiSutun.setHgap(14);
        ikiSutun.add(Tema.alanGrubu("KULLANICI ADI", kullanici), 0, 0);
        ikiSutun.add(Tema.alanGrubu("ŞİFRE", sifre), 1, 0);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(50);
            ikiSutun.getColumnConstraints().add(c);
        }

        VBox form = new VBox(16,
                formBasligi("Hesap Oluştur", "Birkaç bilgiyle hesabını oluştur, ilk uçuşunu hemen planla."),
                Tema.alanGrubu("AD SOYAD", adSoyad),
                ikiSutun,
                Tema.alanGrubu("E-POSTA", eposta),
                Tema.alanGrubu("TELEFON", telefon),
                hata, kaydet, veyaAyirici(), geri);

        bolunmusEkran(stage, form, "Birkaç adımda SkyWay'e katıl.",
                "Hesabını oluştur; rezervasyonlarını, biletlerini ve iptallerini tek yerden yönet.");
    }

    public static void admin(Stage stage) {
        RezervasyonYonetici y = RezervasyonYonetici.getInstance();

        TableView<Ucus> tablo = new TableView<>(FXCollections.observableArrayList(y.getUcuslar()));
        tablo.getColumns().add(sutun("UÇUŞ NO", Ucus::getUcusNo));
        tablo.getColumns().add(sutun("KALKIŞ", u -> Tema.havalimani(u.getKalkisSehri(), u.getKalkisKodu())));
        tablo.getColumns().add(sutun("VARIŞ", u -> Tema.havalimani(u.getVarisSehri(), u.getVarisKodu())));
        tablo.getColumns().add(sutun("TARİH / SAAT", Ucus::getTarihSaat));
        tablo.getColumns().add(sutun("FİYAT", u -> Tema.fiyat(u.getTemelFiyat())));
        tablo.getColumns().add(sutun("BOŞ KOLTUK", u -> String.valueOf(u.getBosKoltukSayisi())));
        tablo.setPlaceholder(new Label("Henüz uçuş yok"));
        VBox.setVgrow(tablo, Priority.ALWAYS);
        adminTablosunuBicimlendir(tablo);

        TextField filtre = Tema.girdi(alan("Uçuş no, şehir veya kod ara"), "Uçuş no, şehir veya kod ara");
        filtre.setPrefWidth(260);

        // Üst bantta özet sayılar (sadece okunur)
        Label sayiUcus = new Label(), sayiRezervasyon = new Label(), sayiDoluluk = new Label(), sayiGelir = new Label();
        Label tabloBasligi = new Label();
        tabloBasligi.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");

        Runnable yenile = () -> {
            Locale tr = Locale.forLanguageTag("tr");
            String aranan = filtre.getText().trim().toLowerCase(tr);
            tablo.getItems().setAll(y.getUcuslar().stream()
                    .filter(u -> (u.getUcusNo() + " " + Tema.rota(u))
                            .toLowerCase(tr).contains(aranan))
                    .collect(java.util.stream.Collectors.toList()));
            adminOzetiniYaz(y, sayiUcus, sayiRezervasyon, sayiDoluluk, sayiGelir);
            tabloBasligi.setText(tablo.getItems().size() + " / " + y.getUcuslar().size() + " uçuş gösteriliyor");
        };
        filtre.textProperty().addListener((o, eski, yeni) -> yenile.run());

        TextField no = Tema.girdi(alan("TK500"), "TK500");
        // Kalkış / varış: 51 havalimanı (ana sayfadaki seçimle aynı görünüm ve klavye kısayolları)
        ComboBox<Havalimani> kalkis = new ComboBox<>(FXCollections.observableArrayList(HavalimaniVerisi.tumu()));
        ComboBox<Havalimani> varis = new ComboBox<>(FXCollections.observableArrayList(HavalimaniVerisi.tumu()));
        for (ComboBox<Havalimani> c : java.util.List.of(kalkis, varis)) {
            c.setPromptText("Havalimanı seç");
            Tema.secimKutusu(c);
            AnaEkranController.havalimaniSecici(c);
            c.setMinHeight(48);
            c.setPrefHeight(48);
        }
        DatePicker tarih = new DatePicker();
        tarih.setPromptText("Gün seç");
        tarih.setEditable(false);
        Tema.tarihSecici(tarih);
        tarih.setMinHeight(44);
        tarih.setPrefHeight(44);
        tarih.setDayCellFactory(d -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                setDisable(bos || gun.isBefore(LocalDate.now()));
            }
        });
        ComboBox<String> saat = secim("Saat seç", "06:00", "08:30", "10:00", "12:00",
                "14:30", "16:00", "18:30", "20:00", "22:30");
        Tema.secimKutusu(saat);
        TextField fiyat = Tema.girdi(alan("1500"), "1500");

        // Form: iki sütunlu, alan başlıkları üstte
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(14);
        String[] basliklar = {"UÇUŞ NO", "FİYAT (TL)", "KALKIŞ", "VARIŞ", "TARİH", "SAAT"};
        Control[] alanlar = {no, fiyat, kalkis, varis, tarih, saat};
        for (int i = 0; i < alanlar.length; i++) {
            alanlar[i].setMaxWidth(Double.MAX_VALUE);
            form.add(Tema.alanGrubu(basliklar[i], alanlar[i]), i % 2, i / 2);
        }
        for (int i = 0; i < 2; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(50);
            form.getColumnConstraints().add(c);
        }

        // Form altındaki bilgi kutusu (pencere açmadan)
        Label durum = Tema.hataEtiketi();
        java.util.function.Consumer<String> hata = m -> { durum.setStyle(Tema.HATA_KUTUSU); Tema.hataGoster(durum, m); };
        java.util.function.Consumer<String> basari = m -> Tema.basariGoster(durum, m);

        Button ekle = buton("+ Uçuş Ekle", ANA_BUTON);
        Tema.hover(ekle, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
        ekle.setOnAction(e -> {
            if (no.getText().isBlank() || kalkis.getValue() == null || varis.getValue() == null
                    || tarih.getValue() == null || saat.getValue() == null) {
                hata.accept("Lütfen tüm alanları doldurun.");
                return;
            }
            if (kalkis.getValue().equals(varis.getValue())) {
                hata.accept("Kalkış ve varış havalimanı aynı olamaz.");
                return;
            }
            if (kalkis.getValue().getSehir().equals(varis.getValue().getSehir())) {
                hata.accept(kalkis.getValue().getIataKodu() + " ve " + varis.getValue().getIataKodu()
                        + " aynı şehirde. Farklı şehirlerden havalimanı seçin.");
                return;
            }
            if (!fiyat.getText().trim().matches("[1-9]\\d{0,6}")) {
                hata.accept("Fiyat sıfırdan büyük tam sayı olmalı.");
                return;
            }
            String zaman = tarih.getValue().format(DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy", Locale.forLanguageTag("tr"))) + " " + saat.getValue();
            try {
                y.ucusEkle(no.getText().trim(), kalkis.getValue(), varis.getValue(), zaman, fiyat.getText().trim());
                yenile.run();
                basari.accept("Uçuş eklendi.");
            } catch (IllegalArgumentException ex) {
                hata.accept(ex.getMessage());
            }
        });

        Button sil = buton("Sil", SIL_BUTON);
        String silNormal = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-cursor: hand;"
                + "-fx-background-color: white; -fx-text-fill: #B83737; -fx-border-color: #F3C4C4; -fx-border-width: 1.5;";
        Tema.hover(sil, silNormal, silNormal.replace("-fx-background-color: white", "-fx-background-color: #FDECEC"));
        sil.setOnAction(e -> {
            Ucus u = tablo.getSelectionModel().getSelectedItem();
            if (u == null) {
                hata.accept("Önce tablodan bir uçuş seçin.");
                return;
            }
            // Silme geri alınamaz: önce onay istenir
            Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
            onay.setTitle("Uçuşu Sil");
            onay.setHeaderText(u.getUcusNo() + " (" + Tema.rota(u) + ") silinecek.");
            onay.setContentText("Emin misiniz?");
            if (onay.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
            try {
                y.ucusSil(u);
                yenile.run();
                basari.accept(u.getUcusNo() + " silindi.");
            } catch (IllegalStateException ex) {
                hata.accept(ex.getMessage());
            }
        });

        // Tablodan uçuş seçince bilgileri forma doldur
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, u) -> {
            if (u == null) return;
            Tema.hataGizle(durum);
            no.setText(u.getUcusNo());
            // Kodu olmayan eski uçuşlarda (ör. Siirt) seçim boş kalır
            kalkis.setValue(u.getKalkisHavalimani());
            varis.setValue(u.getVarisHavalimani());
            fiyat.setText(String.valueOf(u.getTemelFiyat().intValue()));
            int son = u.getTarihSaat().lastIndexOf(' ');
            saat.setValue(u.getTarihSaat().substring(son + 1));
            try {
                tarih.setValue(LocalDate.parse(u.getTarihSaat().substring(0, son),
                        DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("tr"))));
            } catch (java.time.format.DateTimeParseException ex) {
                tarih.setValue(null);
            }
        });

        Button guncelle = buton("Saat / Fiyat Güncelle", ANA_BUTON + "-fx-background-color: #101D35;");
        String guncelleNormal = Tema.BTN_ANA.replace("#19B8C7", Tema.LACIVERT);
        Tema.hover(guncelle, guncelleNormal, guncelleNormal.replace(Tema.LACIVERT, Tema.LACIVERT_ACIK));
        guncelle.setOnAction(e -> {
            Ucus u = tablo.getSelectionModel().getSelectedItem();
            if (u == null) {
                hata.accept("Önce tablodan bir uçuş seçin.");
                return;
            }
            // Uçuş no ve havalimanları değiştirilemez (IATA kodlarıyla karşılaştırılır)
            String secilenKalkis = kalkis.getValue() == null ? null : kalkis.getValue().getIataKodu();
            String secilenVaris = varis.getValue() == null ? null : varis.getValue().getIataKodu();
            if (!u.getUcusNo().equals(no.getText().trim()) || !java.util.Objects.equals(u.getKalkisKodu(), secilenKalkis)
                    || !java.util.Objects.equals(u.getVarisKodu(), secilenVaris)) {
                hata.accept("Uçuş no ve havalimanları güncellenemez. Sadece tarih, saat ve fiyatı değiştirin.");
                return;
            }
            if (tarih.getValue() == null || tarih.getValue().isBefore(LocalDate.now())
                    || saat.getValue() == null || !fiyat.getText().trim().matches("[1-9]\\d{0,6}")) {
                hata.accept("Geçerli bir tarih, saat ve fiyat girin.");
                return;
            }
            String zaman = tarih.getValue().format(DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy", Locale.forLanguageTag("tr"))) + " " + saat.getValue();
            try {
                y.ucusGuncelle(u, zaman, fiyat.getText().trim());
                yenile.run();
                tablo.refresh();
                basari.accept("Uçuş güncellendi.");
            } catch (IllegalArgumentException ex) {
                hata.accept(ex.getMessage());
            }
        });

        // Formu temizleyip yeni uçuş girişine hazırlar (sadece görünüm)
        Button temizle = Tema.ikincilButon("Formu Temizle");
        temizle.setOnAction(e -> {
            tablo.getSelectionModel().clearSelection();
            no.clear();
            fiyat.clear();
            kalkis.setValue(null);
            varis.setValue(null);
            tarih.setValue(null);
            saat.setValue(null);
            Tema.hataGizle(durum);
        });

        for (Button b : new Button[]{ekle, guncelle, sil, temizle}) {
            b.setMaxWidth(Double.MAX_VALUE);
            b.setMinHeight(44);
            b.setPrefHeight(44);
        }
        HBox ikinciSira = new HBox(10, guncelle, sil);
        HBox.setHgrow(guncelle, Priority.ALWAYS);
        sil.setMinWidth(80);

        // Sol: uçuş formu kartı
        Label formBaslik = new Label("Uçuş Ekle / Düzenle");
        formBaslik.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
        Label formAciklama = new Label("Düzenlemek için tablodan bir uçuş seçin; bilgiler forma gelir.");
        formAciklama.setWrapText(true);
        formAciklama.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");
        VBox formKarti = new VBox(16, new VBox(3, formBaslik, formAciklama), form, durum, ekle, ikinciSira, temizle);
        formKarti.setStyle(Tema.KART + "-fx-padding: 22;");
        ScrollPane formKaydirma = new ScrollPane(formKarti);
        formKaydirma.setFitToWidth(true);
        formKaydirma.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formKaydirma.setMinWidth(350);
        formKaydirma.setPrefWidth(350);
        formKaydirma.setMaxWidth(350);
        formKaydirma.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0; -fx-background-insets: 0;");

        // Sağ: uçuş tablosu kartı
        Label tabloBaslik = new Label("Uçuşlar");
        tabloBaslik.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
        Region araBosluk = new Region();
        HBox.setHgrow(araBosluk, Priority.ALWAYS);
        HBox tabloUst = new HBox(12, new VBox(2, tabloBaslik, tabloBasligi), araBosluk, filtre);
        tabloUst.setAlignment(Pos.CENTER_LEFT);
        VBox tabloKarti = new VBox(14, tabloUst, tablo);
        tabloKarti.setStyle(Tema.KART + "-fx-padding: 20 20 16 20;");
        HBox.setHgrow(tabloKarti, Priority.ALWAYS);

        HBox orta = new HBox(20, formKaydirma, tabloKarti);
        orta.setPadding(new Insets(20, 24, 20, 24));
        VBox.setVgrow(orta, Priority.ALWAYS);

        // Üst bant: başlık ve özet kutuları
        Label baslik = new Label("Admin Paneli");
        baslik.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label altBaslik = new Label("Uçuşları ekleyin, güncelleyin ve kaldırın.");
        altBaslik.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Tema.METIN_ACIK + ";");
        Region bantBosluk = new Region();
        HBox.setHgrow(bantBosluk, Priority.ALWAYS);
        HBox bant = new HBox(12, new VBox(3, baslik, altBaslik), bantBosluk,
                ozetKutusu("UÇUŞ", sayiUcus), ozetKutusu("AKTİF REZERVASYON", sayiRezervasyon),
                ozetKutusu("DOLULUK", sayiDoluluk), ozetKutusu("GELİR", sayiGelir));
        bant.setAlignment(Pos.CENTER_LEFT);
        bant.setStyle("-fx-padding: 18 28 18 32; -fx-background-color: linear-gradient(to right, #101D35, #1C4E80 60%, #19B8C7);");

        UstMenu menu = new UstMenu();
        menu.setAktif("admin");

        yenile.run();

        VBox kok = new VBox(menu, bant, orta);
        kok.setStyle(Tema.YAZI_TIPI + "-fx-background-color: " + Tema.ZEMIN + ";");
        Tema.ekranaGec(stage, kok);
    }

    // ---- Admin panelinin görsel parçaları ----

    private static VBox ozetKutusu(String baslik, Label deger) {
        deger.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label b = new Label(baslik);
        b.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + Tema.METIN_ACIK + ";");
        VBox v = new VBox(1, deger, b);
        v.setMinWidth(Region.USE_PREF_SIZE);
        v.setStyle("-fx-background-color: rgba(255,255,255,0.10); -fx-background-radius: 12;"
                + "-fx-border-color: rgba(255,255,255,0.18); -fx-border-radius: 12; -fx-padding: 8 16;");
        return v;
    }

    /** Özet sayıları mevcut listelerden hesaplar; hiçbir veriyi değiştirmez. */
    private static void adminOzetiniYaz(RezervasyonYonetici y, Label ucus, Label rezervasyon, Label doluluk, Label gelir) {
        int toplamKoltuk = 0, doluKoltuk = 0;
        for (Ucus u : y.getUcuslar()) {
            toplamKoltuk += u.getKoltuklar().size();
            doluKoltuk += u.getKoltuklar().size() - u.getBosKoltukSayisi();
        }
        double ciro = 0;
        int aktif = 0;
        for (Rezervasyon r : y.getTumRezervasyonlar()) {
            if ("ONAYLANDI".equals(r.getDurum())) {
                aktif++;
                ciro += r.getToplamFiyat();
            }
        }
        ucus.setText(String.valueOf(y.getUcuslar().size()));
        rezervasyon.setText(String.valueOf(aktif));
        doluluk.setText(toplamKoltuk == 0 ? "%0" : "%" + Math.round(doluKoltuk * 100.0 / toplamKoltuk));
        gelir.setText(Tema.fiyat(ciro));
    }

    private static void adminTablosunuBicimlendir(TableView<Ucus> tablo) {
        Tema.tablo(tablo);
        tablo.setFixedCellSize(54);
        double[] genislik = {90, 110, 110, 150, 110, 100};
        for (int i = 0; i < tablo.getColumns().size(); i++) {
            TableColumn<Ucus, ?> s = tablo.getColumns().get(i);
            s.setPrefWidth(genislik[i]);
        }
        tablo.getColumns().get(0).setMinWidth(92);
        tablo.getColumns().get(5).setMinWidth(100);
        tablo.getColumns().get(4).setMinWidth(100);
        String koyu = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";";
        adminHucre(tablo.getColumns().get(0), s -> etiket(s, koyu));
        // "İstanbul (SAW)" iki satırda: şehir üstte, IATA kodu rozet olarak altta
        Function<String, Node> havalimaniHucresi = s -> {
            int p = s.lastIndexOf(" (");
            if (p <= 0 || !s.endsWith(")")) return etiket(s, koyu);
            VBox v = new VBox(2, etiket(s.substring(0, p), koyu), Tema.kodRozeti(s.substring(p + 2, s.length() - 1)));
            v.setAlignment(Pos.CENTER_LEFT);
            return v;
        };
        adminHucre(tablo.getColumns().get(1), havalimaniHucresi);
        adminHucre(tablo.getColumns().get(2), havalimaniHucresi);
        adminHucre(tablo.getColumns().get(3), s -> {
            int b = s.lastIndexOf(' ');
            if (b <= 0) return etiket(s, "-fx-font-size: 13px; -fx-text-fill: #475569;");
            VBox v = new VBox(1, etiket(s.substring(0, b), "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";"),
                    etiket(s.substring(b + 1), "-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";"));
            v.setAlignment(Pos.CENTER_LEFT);
            return v;
        });
        adminHucre(tablo.getColumns().get(4), s -> etiket(s, "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + Tema.TURKUAZ_KOYU + ";"));
        adminHucre(tablo.getColumns().get(5), s -> {
            int bos = Integer.parseInt(s);
            return bos > 20 ? Tema.rozet(bos + " koltuk", "#E7F6EF", "#248A60")
                    : bos >= 10 ? Tema.rozet(bos + " koltuk", "#FEF3E2", "#B7791F")
                    : Tema.rozet(bos + " koltuk", "#FDECEC", "#B83737");
        });
        tablo.setRowFactory(tv -> {
            TableRow<Ucus> satir = new TableRow<>() {
                @Override
                protected void updateItem(Ucus u, boolean bos) {
                    super.updateItem(u, bos);
                    Tema.satirStili(this);
                }
            };
            satir.selectedProperty().addListener((o, a, b) -> Tema.satirStili(satir));
            satir.hoverProperty().addListener((o, a, b) -> Tema.satirStili(satir));
            return satir;
        });
    }

    @SuppressWarnings("unchecked")
    private static void adminHucre(TableColumn<Ucus, ?> sutun, Function<String, Node> gorunum) {
        ((TableColumn<Ucus, String>) sutun).setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String deger, boolean bos) {
                super.updateItem(deger, bos);
                setText(null);
                setGraphic(bos || deger == null ? null : gorunum.apply(deger));
                setAlignment(Pos.CENTER_LEFT);
                setStyle("-fx-padding: 0 0 0 12; -fx-background-color: transparent; -fx-border-color: transparent;");
            }
        });
    }

    private static Label etiket(String yazi, String stil) {
        Label l = new Label(yazi);
        l.setStyle(stil);
        return l;
    }

    private static TableColumn<Ucus, String> sutun(String baslik, Function<Ucus, String> deger) {
        TableColumn<Ucus, String> s = new TableColumn<>(baslik);
        s.setCellValueFactory(h -> new SimpleStringProperty(deger.apply(h.getValue())));
        return s;
    }

    private static ComboBox<String> secim(String ipucu, String... degerler) {
        ComboBox<String> c = new ComboBox<>(FXCollections.observableArrayList(degerler));
        c.setPromptText(ipucu);
        c.setVisibleRowCount(10);
        c.setStyle(KUTU);
        return c;
    }

    private static Button buton(String yazi, String stil) {
        Button b = new Button(yazi);
        b.setStyle(stil);
        return b;
    }

    private static TextField alan(String ipucu) {
        TextField t = new TextField();
        t.setPromptText(ipucu);
        t.setStyle(KUTU);
        return t;
    }

    private static void anaEkran(Stage stage) {
        try {
            Tema.ekranaGec(stage, FXMLLoader.load(Ekranlar.class.getResource("/fxml/ana-ekran.fxml")));
        } catch (java.io.IOException e) {
            e.printStackTrace();
            mesaj("Ana ekran açılamadı.");
        }
    }

    private static void mesaj(String m) {
        new Alert(Alert.AlertType.INFORMATION, m).showAndWait();
    }
}