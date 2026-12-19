package com.example.ucakrezervasyon;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class HesabimController {

    // Profil Bilgileri
    @FXML private Label lblAdSoyad;
    @FXML private Label lblEposta;
    @FXML private Label lblTelefon;

    // Seyahat Tablosu
    @FXML private TableView<Rezervasyon> tableSeyahatler;
    @FXML private TableColumn<Rezervasyon, String> colPnr;
    @FXML private TableColumn<Rezervasyon, String> colRota;
    @FXML private TableColumn<Rezervasyon, String> colTarih;
    @FXML private TableColumn<Rezervasyon, String> colDurum;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private TableColumn<Rezervasyon, String> colKoltuk;
    @FXML private TableColumn<Rezervasyon, String> colTutar;
    @FXML private Label lblBasHarf;
    @FXML private Label lblKullaniciAdi;
    @FXML private Label lblToplam;
    @FXML private Label lblAktif;
    @FXML private Label lblIptal;
    @FXML private Label lblMesaj;
    @FXML private Label lblSecim;
    @FXML private VBox kutuHesapIslemleri;
    @FXML private Button btnDetay;
    @FXML private Button btnIptalEt;
    @FXML private Button btnUcusAra;

    private static final String IPTAL_BTN = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 0 18; -fx-cursor: hand;"
            + "-fx-background-color: " + Tema.HATA + "; -fx-text-fill: white;";
    private static final String IPTAL_BTN_UZERINDE = IPTAL_BTN.replace(Tema.HATA, "#B83737");

    @FXML
    public void initialize() {
        // Tablo Sütunlarını Bağlama
        colPnr.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRezervasyonNo()));
        // Üst satır şehirler, alt satır IATA kodları (hücre iki satırda gösterir)
        colRota.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getKalkisSehri() + " ➔ " + cellData.getValue().getUcus().getVarisSehri()
                + "\n" + Tema.kodRotasi(cellData.getValue().getUcus())));
        colTarih.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getTarihSaat()));
        colDurum.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurum()));
        colKoltuk.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKoltuk().getKoltukNo()));
        colTutar.setCellValueFactory(cellData -> new SimpleStringProperty(Tema.fiyat(cellData.getValue().getToplamFiyat())));

        verileriYukle();
        tabloyuHazirla();

        // Bilete çift tıklayınca detayları göster
        tableSeyahatler.setRowFactory(tv -> {
            TableRow<Rezervasyon> satir = new TableRow<>() {
                @Override
                protected void updateItem(Rezervasyon r, boolean bos) {
                    super.updateItem(r, bos);
                    Tema.satirStili(this);
                }
            };
            satir.selectedProperty().addListener((o, a, b) -> Tema.satirStili(satir));
            satir.hoverProperty().addListener((o, a, b) -> Tema.satirStili(satir));
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) detayGoster(satir.getItem());
            });
            return satir;
        });

        Button cikis = new Button("Çıkış Yap");
        cikis.setOnAction(e -> {
            RezervasyonYonetici.getInstance().cikisYap();
            Ekranlar.giris((Stage) cikis.getScene().getWindow());
        });
        cikisStili(cikis);
        kutuHesapIslemleri.getChildren().add(cikis);
        if (RezervasyonYonetici.getInstance().getAktif().isAdmin()) {
            Button panel = new Button("Admin Paneli");
            panel.setOnAction(e -> Ekranlar.admin((Stage) panel.getScene().getWindow()));
            panel.setMaxWidth(Double.MAX_VALUE);
            panel.setPrefHeight(42);
            Tema.hover(panel, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
            kutuHesapIslemleri.getChildren().add(0, panel);
        }

        // Butonlar: seçim yokken pasif; seçim alt çubukta özetlenir
        Tema.hover(btnDetay, Tema.BTN_IKINCIL, Tema.BTN_IKINCIL_UZERINDE);
        Tema.hover(btnIptalEt, IPTAL_BTN, IPTAL_BTN_UZERINDE);
        Tema.hover(btnUcusAra, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
        btnDetay.disableProperty().bind(tableSeyahatler.getSelectionModel().selectedItemProperty().isNull());
        btnIptalEt.disableProperty().bind(tableSeyahatler.getSelectionModel().selectedItemProperty().isNull());
        tableSeyahatler.getSelectionModel().selectedItemProperty().addListener((o, eski, r) -> {
            Tema.hataGizle(lblMesaj);
            lblSecim.setText(r == null ? "Henüz bir bilet seçmediniz"
                    : "Seçili: " + r.getRezervasyonNo() + "  ·  " + Tema.rota(r.getUcus()));
        });
    }

    private void verileriYukle() {
        RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
        List<Rezervasyon> tumRzv = yonetici.getBenimRezervasyonlarim();

        Kullanici k = yonetici.getAktif();
        lblAdSoyad.setText(k.getAdSoyad());
        lblEposta.setText(k.getEposta());
        lblTelefon.setText(k.getTelefon());
        lblBasHarf.setText(UstMenu.basHarfler(k.getAdSoyad()));
        lblKullaniciAdi.setText("@" + k.getKullaniciAdi() + (k.isAdmin() ? "  ·  Yönetici" : ""));

        ObservableList<Rezervasyon> liste = FXCollections.observableArrayList(tumRzv);
        tableSeyahatler.setItems(liste);
        sayilariGuncelle();
    }

    // ---- Sadece görünüm ----

    private void sayilariGuncelle() {
        long iptal = tableSeyahatler.getItems().stream().filter(r -> "IPTAL_EDILDI".equals(r.getDurum())).count();
        lblToplam.setText(String.valueOf(tableSeyahatler.getItems().size()));
        lblIptal.setText(String.valueOf(iptal));
        lblAktif.setText(String.valueOf(tableSeyahatler.getItems().size() - iptal));
    }

    private void tabloyuHazirla() {
        Tema.tablo(tableSeyahatler);
        colPnr.setPrefWidth(100);
        colRota.setPrefWidth(150);
        colTarih.setPrefWidth(115);
        colKoltuk.setPrefWidth(66);
        colKoltuk.setMinWidth(66);
        colTutar.setPrefWidth(104);
        colTutar.setMinWidth(100);
        colDurum.setPrefWidth(104);
        colDurum.setMinWidth(100);

        hucre(colPnr, s -> metin(s, "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";"));
        hucre(colRota, s -> {
            String[] p = s.split("\n", 2);
            Label sehirler = metin(p[0], "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
            if (p.length < 2 || p[1].isEmpty()) return sehirler;
            VBox v = new VBox(1, sehirler, metin(p[1], "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + Tema.TURKUAZ_KOYU + ";"));
            v.setAlignment(Pos.CENTER_LEFT);
            return v;
        });
        // "18 Aralık 2026 10:00" iki satırda: tarih üstte, saat altta
        hucre(colTarih, s -> {
            int b = s.lastIndexOf(' ');
            if (b <= 0) return metin(s, "-fx-font-size: 13px; -fx-text-fill: #475569;");
            VBox v = new VBox(1, metin(s.substring(0, b), "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";"),
                    metin(s.substring(b + 1), "-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";"));
            v.setAlignment(Pos.CENTER_LEFT);
            return v;
        });
        hucre(colKoltuk, s -> metin(s, "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.TURKUAZ_KOYU + ";"));
        hucre(colTutar, s -> metin(s, "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";"));
        hucre(colDurum, s -> "IPTAL_EDILDI".equals(s) ? Tema.rozet("İptal Edildi", "#FDECEC", "#B83737")
                : "ONAYLANDI".equals(s) ? Tema.rozet("Onaylandı", "#E7F6EF", "#248A60")
                : Tema.rozet(s, "#F1F5F9", "#475569"));
    }

    private void hucre(TableColumn<Rezervasyon, String> s, Function<String, Node> gorunum) {
        s.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String deger, boolean bos) {
                super.updateItem(deger, bos);
                setText(null);
                setGraphic(bos || deger == null ? null : gorunum.apply(deger));
                setAlignment(Pos.CENTER_LEFT);
                // İptal edilmiş biletler soluk görünür
                Rezervasyon r = getTableRow() == null ? null : getTableRow().getItem();
                boolean iptal = !bos && r != null && "IPTAL_EDILDI".equals(r.getDurum()) && s != colDurum;
                setStyle("-fx-padding: 0 0 0 12; -fx-background-color: transparent; -fx-border-color: transparent;"
                        + (iptal ? "-fx-opacity: 0.5;" : ""));
            }
        });
    }

    private static Label metin(String yazi, String stil) {
        Label l = new Label(yazi);
        l.setStyle(stil);
        return l;
    }

    private static void cikisStili(Button b) {
        b.setMaxWidth(Double.MAX_VALUE);
        b.setPrefHeight(42);
        String normal = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-cursor: hand;"
                + "-fx-background-color: white; -fx-text-fill: #B83737; -fx-border-color: #F3C4C4; -fx-border-width: 1.5;";
        Tema.hover(b, normal, normal.replace("-fx-background-color: white", "-fx-background-color: #FDECEC"));
    }

    private void mesajHata(String mesaj) {
        lblMesaj.setStyle(Tema.HATA_KUTUSU);
        Tema.hataGoster(lblMesaj, mesaj);
    }

    @FXML
    public void detayGosterTiklandi(ActionEvent event) {
        Rezervasyon secilen = tableSeyahatler.getSelectionModel().getSelectedItem();
        if (secilen != null) detayGoster(secilen);
    }

    private void detayGoster(Rezervasyon r) {
        Yolcu y = r.getYolcu();
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Bilet Detayı");
        a.setHeaderText("PNR: " + r.getRezervasyonNo() + " (" + r.getDurum() + ")");
        a.setContentText(
                "Yolcu: " + y.getTamAd()
                        + "\nT.C. No: " + y.getKimlikNo()
                        + "\nTelefon: " + y.getTelefon()
                        + "\nE-posta: " + y.getEposta()
                        + "\nUçuş: " + r.getUcus()
                        + "\nHavalimanları: " + Tema.havalimaniAdlari(r.getUcus())
                        + "\nKoltuk: " + r.getKoltuk().getKoltukNo()
                        + "\nBagaj: " + r.getBagaj()
                        + "\nTutar: " + String.format("%.2f TL", r.getToplamFiyat()));
        a.showAndWait();
    }

    @FXML
    public void biletIptalEt(ActionEvent event) {
        Rezervasyon secilen = tableSeyahatler.getSelectionModel().getSelectedItem();

        if (secilen == null) {
            mesajHata("Lütfen iptal edilecek seyahati seçin.");
            return;
        }

        if (secilen.getDurum().equals("IPTAL_EDILDI")) {
            mesajHata("Bu bilet zaten iptal edilmiş.");
            return;
        }

        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("İptal Onayı");
        onay.setHeaderText(secilen.getRezervasyonNo() + " PNR numaralı bilet iptal edilecek.");
        onay.setContentText("Emin misiniz?");

        Optional<ButtonType> sonuc = onay.showAndWait();
        if (sonuc.isPresent() && sonuc.get() == ButtonType.OK) {
            RezervasyonYonetici.getInstance().rezervasyonIptalEt(secilen.getRezervasyonNo());
            tableSeyahatler.refresh();
            sayilariGuncelle();
            Tema.basariGoster(lblMesaj, secilen.getRezervasyonNo() + " numaralı biletiniz iptal edildi. Koltuk tekrar satışa açıldı.");
        }
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/ana-ekran.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
