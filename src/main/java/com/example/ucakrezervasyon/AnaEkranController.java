package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class AnaEkranController {

    // Kalkış ve varış artık şehir değil havalimanı seçer (aynı şehirdeki havalimanları ayrı ayrı listelenir)
    @FXML private ComboBox<Havalimani> cmbKalkis;
    @FXML private ComboBox<Havalimani> cmbVaris;
    @FXML private DatePicker dpTarih;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private Label lblMenuAktif;
    @FXML private Button btnRezervasyonlarim;
    @FXML private Button btnAdmin;
    @FXML private Button btnCikis;
    @FXML private Label lblBasHarf;
    @FXML private Label lblKullanici;
    @FXML private Button btnYerDegistir;
    @FXML private Button btnAra;
    @FXML private Label lblHata;
    @FXML private HBox kutuPopulerRotalar;

    // Ana sayfada kısayol olarak gösterilen rotalar (IATA kodlarıyla)
    private static final String[][] POPULER_ROTALAR = {
            {"IST", "ESB"}, {"IST", "AYT"}, {"IST", "ADB"}, {"ESB", "ADB"}
    };

    @FXML
    public void initialize() {
        // 51 havalimanı; şehir, sonra havalimanı adına göre sıralı
        cmbKalkis.getItems().addAll(HavalimaniVerisi.tumu());
        cmbVaris.getItems().addAll(HavalimaniVerisi.tumu());

        // Kullanıcı havalimanı değiştirdiği an takvimi yeniden hesapla
        cmbKalkis.setOnAction(e -> takvimiGuncelle());
        cmbVaris.setOnAction(e -> takvimiGuncelle());

        takvimiGuncelle();

        gorunumuHazirla();
    }

    // ---- Sadece görünüm: stiller, kullanıcı bilgisi, popüler rotalar ----
    private void gorunumuHazirla() {
        lblMenuAktif.setStyle(Tema.MENU_AKTIF);
        Tema.menuLinki(btnRezervasyonlarim);
        Tema.menuLinki(btnAdmin);
        Tema.menuLinki(btnCikis);

        Tema.secimKutusu(cmbKalkis);
        Tema.secimKutusu(cmbVaris);
        havalimaniSecici(cmbKalkis);
        havalimaniSecici(cmbVaris);
        dpTarih.setEditable(false); // tarih sadece takvimden seçilir (elle hatalı yazım olmasın)
        Tema.tarihSecici(dpTarih);
        Tema.hover(btnYerDegistir, Tema.YUVARLAK_BTN, Tema.YUVARLAK_BTN_UZERINDE);
        Tema.hover(btnAra, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);

        // Seçim değişince eski hata mesajını gizle
        cmbKalkis.valueProperty().addListener((o, eski, yeni) -> Tema.hataGizle(lblHata));
        cmbVaris.valueProperty().addListener((o, eski, yeni) -> Tema.hataGizle(lblHata));

        Kullanici k = RezervasyonYonetici.getInstance().getAktif();
        if (k != null) {
            lblKullanici.setText(k.getAdSoyad());
            lblBasHarf.setText(basHarfler(k.getAdSoyad()));
            btnAdmin.setVisible(k.isAdmin());
            btnAdmin.setManaged(k.isAdmin());
        }

        populerRotalariGoster();
    }

    private static String basHarfler(String adSoyad) {
        StringBuilder s = new StringBuilder();
        for (String parca : adSoyad.trim().split("\\s+")) {
            if (!parca.isEmpty() && s.length() < 2) s.append(parca.charAt(0));
        }
        return s.length() == 0 ? "?" : s.toString().toUpperCase(Locale.forLanguageTag("tr"));
    }

    // ---- Havalimanı seçim kutusu (sadece görünüm ve klavye kolaylığı) ----

    private static final String KOD_ROZETI = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + Tema.TURKUAZ_KOYU + ";"
            + "-fx-background-color: #E8F8FA; -fx-background-radius: 6; -fx-padding: 2 6;";

    /**
     * Liste satırı: şehir ve IATA kodu üstte, havalimanı adı altta. Seçili değer de aynı şekilde
     * hem şehri hem havalimanı adını gösterir. Klavyeden şehir adı veya IATA kodu yazınca ilgili havalimanına gider.
     */
    // Admin panelindeki havalimanı seçimleri de aynı görünümü kullanır (Ekranlar.admin)
    static void havalimaniSecici(ComboBox<Havalimani> kutu) {
        kutu.setVisibleRowCount(9);
        // Uzun havalimanı adları kutuyu genişletip tarih alanını daraltmasın: genişliği içerik değil satır belirlesin
        kutu.setPrefWidth(200);
        kutu.setMinWidth(150);
        kutu.setCellFactory(lv -> havalimaniHucresi(kutu, false));
        kutu.setButtonCell(havalimaniHucresi(kutu, true));
        kutu.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Havalimani h) { return h == null ? "" : h.toString(); }
            @Override public Havalimani fromString(String s) { return null; }
        });
        // Açılan liste, uzun havalimanı adları okunsun diye kutudan biraz daha geniş
        kutu.skinProperty().addListener((o, eski, yeni) -> {
            if (yeni instanceof javafx.scene.control.skin.ComboBoxListViewSkin<?> s && s.getPopupContent() instanceof Region liste) {
                liste.setMinWidth(380);
                liste.setPrefWidth(380);
            }
        });
        // Klavyeyle hızlı seçim: "ank" -> Ankara, "saw" -> Sabiha Gökçen
        StringBuilder yazilan = new StringBuilder();
        long[] sonTus = {0};
        kutu.addEventHandler(javafx.scene.input.KeyEvent.KEY_TYPED, e -> {
            String c = e.getCharacter();
            if (c == null || c.isEmpty() || !Character.isLetter(c.charAt(0))) return;
            long simdi = System.currentTimeMillis();
            if (simdi - sonTus[0] > 1000) yazilan.setLength(0);
            sonTus[0] = simdi;
            yazilan.append(c);
            Havalimani bulunan = klavyeIleBul(kutu.getItems(), yazilan.toString());
            if (bulunan != null) {
                kutu.setValue(bulunan);
                if (kutu.getSkin() instanceof javafx.scene.control.skin.ComboBoxListViewSkin<?> s
                        && s.getPopupContent() instanceof ListView<?> liste) {
                    liste.scrollTo(kutu.getItems().indexOf(bulunan));
                }
            }
            e.consume();
        });
    }

    // Önce IATA kodu (tam 3 harf ise), sonra şehir adının başı, sonra havalimanı adının başı eşleşir
    static Havalimani klavyeIleBul(List<Havalimani> liste, String yazilan) {
        String aranan = Havalimani.normalize(yazilan);
        if (aranan.length() == 3) {
            Havalimani kod = HavalimaniVerisi.bul(yazilan);
            if (kod != null && liste.contains(kod)) return kod;
        }
        for (Havalimani h : liste) if (Havalimani.normalize(h.getSehir()).startsWith(aranan)) return h;
        for (Havalimani h : liste) if (Havalimani.normalize(h.getAd()).startsWith(aranan)) return h;
        return null;
    }

    private static ListCell<Havalimani> havalimaniHucresi(ComboBox<Havalimani> kutu, boolean secimAlani) {
        return new ListCell<>() {
            private final Label sehir = new Label();
            private final Label kod = new Label();
            private final Label ad = new Label();
            private final VBox icerik;
            {
                sehir.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
                kod.setStyle(KOD_ROZETI);
                ad.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");
                ad.setMinWidth(0);
                HBox ust = new HBox(8, sehir, kod);
                ust.setAlignment(Pos.CENTER_LEFT);
                icerik = new VBox(1, ust, ad);
                icerik.setMinWidth(0);
                setStyle(secimAlani ? "-fx-padding: 0 0 0 9; -fx-background-color: transparent;" : "-fx-padding: 7 12 7 12;");
            }

            @Override
            protected void updateItem(Havalimani h, boolean bos) {
                super.updateItem(h, bos);
                if (bos || h == null) {
                    setGraphic(null);
                    // Seçim yokken ipucu metni görünsün
                    setText(secimAlani ? kutu.getPromptText() : null);
                    if (secimAlani) setStyle("-fx-padding: 0 0 0 9; -fx-background-color: transparent; -fx-text-fill: #8A97AB;");
                } else {
                    sehir.setText(h.getSehir());
                    kod.setText(h.getIataKodu());
                    ad.setText(h.getAd());
                    setText(null);
                    setGraphic(icerik);
                    if (secimAlani) setStyle("-fx-padding: 0 0 0 9; -fx-background-color: transparent;");
                }
                setTooltip(bos || h == null ? null : new Tooltip(h.toString()));
            }
        };
    }

    private void populerRotalariGoster() {
        List<Ucus> ucuslar = RezervasyonYonetici.getInstance().getUcuslar();
        for (String[] rota : POPULER_ROTALAR) {
            Havalimani kalkis = HavalimaniVerisi.bul(rota[0]), varis = HavalimaniVerisi.bul(rota[1]);
            // Sadece okuma: bu rotadaki (IATA kodlarıyla) sefer sayısı ve en düşük fiyat
            long seferSayisi = ucuslar.stream()
                    .filter(u -> rota[0].equals(u.getKalkisKodu()) && rota[1].equals(u.getVarisKodu())).count();
            BigDecimal enDusuk = ucuslar.stream()
                    .filter(u -> rota[0].equals(u.getKalkisKodu()) && rota[1].equals(u.getVarisKodu()))
                    .map(Ucus::getTemelFiyat).min(BigDecimal::compareTo).orElse(null);
            kutuPopulerRotalar.getChildren().add(rotaKarti(kalkis, varis, seferSayisi, enDusuk));
        }
    }

    private VBox rotaKarti(Havalimani kalkisH, Havalimani varisH, long seferSayisi, BigDecimal enDusuk) {
        String kalkis = kalkisH.getSehir(), varis = varisH.getSehir();
        Label lKalkis = new Label(kalkis);
        Label lVaris = new Label(varis);
        String sehirStili = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";";
        lKalkis.setStyle(sehirStili);
        lVaris.setStyle(sehirStili);
        SVGPath ok = new SVGPath();
        ok.setContent("M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z");
        ok.setStyle("-fx-fill: " + Tema.TURKUAZ + ";");
        ok.setScaleX(0.7);
        ok.setScaleY(0.7);
        HBox rotaSatiri = new HBox(4, lKalkis, new javafx.scene.Group(ok), lVaris);
        rotaSatiri.setAlignment(Pos.CENTER_LEFT);

        Label sefer = new Label(kalkisH.getIataKodu() + " → " + varisH.getIataKodu() + "  ·  "
                + (seferSayisi > 0 ? seferSayisi + " sefer" : "planlanmış sefer yok"));
        sefer.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");

        Label fiyat = new Label(enDusuk != null ? Tema.fiyat(enDusuk) + "'den başlayan" : "Uçuşları gör");
        fiyat.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.TURKUAZ_KOYU + ";");
        fiyat.setWrapText(true);

        VBox kart = new VBox(6, rotaSatiri, sefer, fiyat);
        HBox.setHgrow(kart, Priority.ALWAYS);
        kart.setMaxWidth(Double.MAX_VALUE);
        kart.setPrefWidth(0);
        String taban = "-fx-background-color: white; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 1.5;"
                + "-fx-padding: 18; -fx-cursor: hand;";
        Tema.hover(kart,
                taban + "-fx-border-color: transparent; -fx-effect: dropshadow(three-pass-box, rgba(16,29,53,0.08), 14, 0, 0, 4);",
                taban + "-fx-border-color: #19B8C7; -fx-effect: dropshadow(three-pass-box, rgba(16,29,53,0.14), 18, 0, 0, 6);");
        kart.setOnMouseClicked(e -> {
            cmbKalkis.setValue(kalkisH);
            cmbVaris.setValue(varisH);
            dpTarih.requestFocus();
        });
        Tooltip.install(kart, new Tooltip(kalkisH + "  →  " + varisH + "\nrotasını arama formuna doldur"));
        return kart;
    }

    private void takvimiGuncelle() {
        Havalimani kalkis = cmbKalkis.getValue();
        Havalimani varis = cmbVaris.getValue();

        // Önceden burada rotayiDoldur() çağrılıp seçilen rotaya rastgele uçuşlar üretiliyordu.
        // Gerçekçi arama için artık uçuş üretilmiyor; sadece kayıtlı uçuşlar gösterilir.
        // (rotayiDoldur metodu RezervasyonYonetici içinde duruyor, sadece buradan çağrılmıyor.)

        dpTarih.setDayCellFactory(new Callback<DatePicker, DateCell>() {
            @Override
            public DateCell call(DatePicker param) {
                return new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        if (!empty && item != null) {
                            LocalDate bugun = LocalDate.now();

                            if (item.isBefore(bugun)) {
                                setDisable(true);
                                setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #A0AEC0;");
                            } else if (kalkis != null && varis != null) {
                                String gun = item.format(DateTimeFormatter.ofPattern(
                                        "dd MMMM yyyy", Locale.forLanguageTag("tr")));
                                boolean ucusVar = RezervasyonYonetici.getInstance().getUcuslar().stream()
                                        .anyMatch(u -> kalkis.getIataKodu().equals(u.getKalkisKodu())
                                                && varis.getIataKodu().equals(u.getVarisKodu())
                                                && u.getTarihSaat().startsWith(gun));
                                if (ucusVar) {
                                    setStyle("-fx-background-color: #248A60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                                    setTooltip(new Tooltip(kalkis.getIataKodu() + " → " + varis.getIataKodu() + " uçuşu var!"));
                                }
                            }
                        }
                    }
                };
            }
        });
    }

    @FXML
    public void ucusAraTiklandi(ActionEvent event) {
        Havalimani kalkis = cmbKalkis.getValue();
        Havalimani varis = cmbVaris.getValue();
        LocalDate secilenTarih = dpTarih.getValue();

        // 1-2) İki seçim de zorunlu
        if (kalkis == null && varis == null) {
            aramaHatasi("Lütfen kalkış ve varış havalimanını seçin.");
            return;
        }
        if (kalkis == null) {
            aramaHatasi("Lütfen kalkış havalimanını seçin.");
            return;
        }
        if (varis == null) {
            aramaHatasi("Lütfen varış havalimanını seçin.");
            return;
        }
        // Kalkış ve varış aynı havalimanı olamaz; aynı şehrin iki havalimanı arasında da uçuş yoktur
        if (kalkis.equals(varis)) {
            aramaHatasi("Kalkış ve varış havalimanı aynı olamaz.");
            return;
        }
        if (kalkis.getSehir().equals(varis.getSehir())) {
            aramaHatasi(kalkis.getIataKodu() + " ve " + varis.getIataKodu() + " aynı şehirde (" + kalkis.getSehir()
                    + "). Lütfen farklı bir şehirdeki havalimanını seçin.");
            return;
        }

        String tarihStr = "Tarih Belirtilmedi";
        if (secilenTarih != null) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("tr"));
            tarihStr = secilenTarih.format(dtf);
        }

        // 3-6) Arama IATA kodlarıyla yapılır; sadece bu iki havalimanı arasındaki kayıtlı uçuşlar döner
        RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
        List<Ucus> bulunanUcuslar;
        try {
            bulunanUcuslar = yonetici.ucusAraKod(kalkis.getIataKodu(), varis.getIataKodu(), tarihStr);
        } catch (IllegalArgumentException ex) {
            aramaHatasi(ex.getMessage());
            return;
        }
        // 7) Uçuş yoksa açık bir mesaj
        if (bulunanUcuslar.isEmpty()) {
            String rota = kalkis.getSehir() + " (" + kalkis.getIataKodu() + ") → " + varis.getSehir() + " (" + varis.getIataKodu() + ")";
            boolean rotadaUcusVar = secilenTarih != null
                    && !yonetici.ucusAraKod(kalkis.getIataKodu(), varis.getIataKodu(), "Tarih Belirtilmedi").isEmpty();
            aramaHatasi(rotadaUcusVar
                    ? rota + " rotasında " + tarihStr + " tarihinde uçuş yok. Takvimde yeşil işaretli günleri deneyin."
                    : rota + " rotasında planlanmış uçuş bulunmuyor. Farklı bir havalimanı veya rota deneyin.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ucus-ekran.fxml"));
            Parent root = loader.load();
            UcusController ucusController = loader.getController();
            ucusController.aramaSonuclariniYukle(bulunanUcuslar);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            hataGoster("Hata", "Uçuş ekranı yüklenirken bir sorun oluştu.");
        }
    }

    // YENİ HESABIM EKRANINA GEÇİŞ METODU
    @FXML
    public void rezervasyonlarimaGit(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/hesabim-ekran.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            hataGoster("Hata", "Hesabım ekranı yüklenemedi. Lütfen fxml dosyasını kontrol edin.");
        }
    }

    // Kalkış ve varış şehirlerini yer değiştirir
    @FXML
    public void yerDegistir(ActionEvent event) {
        Havalimani eskiKalkis = cmbKalkis.getValue();
        cmbKalkis.setValue(cmbVaris.getValue());
        cmbVaris.setValue(eskiKalkis);
    }

    // Admin kullanıcı için yönetim paneline dönüş
    @FXML
    public void adminPanelineGit(ActionEvent event) {
        Ekranlar.admin((Stage) ((Node) event.getSource()).getScene().getWindow());
    }

    @FXML
    public void cikisYap(ActionEvent event) {
        RezervasyonYonetici.getInstance().cikisYap();
        Ekranlar.giris((Stage) ((Node) event.getSource()).getScene().getWindow());
    }

    // Arama formundaki hatalar pencere açmadan form içinde gösterilir
    private void aramaHatasi(String mesaj) {
        Tema.hataGoster(lblHata, mesaj);
    }

    private void hataGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(baslik); alert.setHeaderText(null); alert.setContentText(mesaj); alert.showAndWait();
    }
}
