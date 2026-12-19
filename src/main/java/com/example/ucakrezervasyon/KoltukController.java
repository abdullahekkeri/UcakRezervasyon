package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KoltukController {

    @FXML private Label lblUcusBilgi;
    @FXML private Label lblSecilenKoltuk;
    @FXML private GridPane gridKoltuklar;

    @FXML private RadioButton rbErkek;
    @FXML private RadioButton rbKadin;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private Label lblUcusTarih;
    @FXML private Label lblSinif;
    @FXML private Label lblFiyat;
    @FXML private Label lblHata;
    @FXML private VBox kutuAciklama;
    @FXML private Button btnIlerle;
    @FXML private Button btnIptal;
    @FXML private ScrollPane kaydirmaHarita;
    @FXML private StackPane haritaKutusu;

    private Ucus secilenUcus;
    private Koltuk secilenKoltuk;
    private Button secilenKoltukButonu;

    // ---- Koltuk görünümleri ----
    private static final double KOLTUK_EN = 40, KOLTUK_BOY = 46;
    private static final String KOLTUK_TABAN = "-fx-background-radius: 10 10 4 4; -fx-border-radius: 10 10 4 4;"
            + "-fx-border-width: 1.5; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 0; -fx-opacity: 1;";
    private static final String DOLU_ERKEK = KOLTUK_TABAN + "-fx-background-color: #3B82F6; -fx-border-color: #2563EB; -fx-text-fill: white;";
    private static final String DOLU_KADIN = KOLTUK_TABAN + "-fx-background-color: #EC4899; -fx-border-color: #DB2777; -fx-text-fill: white;";
    private static final String DOLU_DIGER = KOLTUK_TABAN + "-fx-background-color: #94A3B8; -fx-border-color: #64748B; -fx-text-fill: white;";
    private static final String BOS_EKONOMI = KOLTUK_TABAN + "-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-text-fill: #475569; -fx-cursor: hand;";
    private static final String BOS_BUSINESS = KOLTUK_TABAN + "-fx-background-color: #F5F3FF; -fx-border-color: #A78BFA; -fx-text-fill: #5B21B6; -fx-cursor: hand;";
    private static final String UZERINDE = KOLTUK_TABAN + "-fx-background-color: #E8F8FA; -fx-border-color: #19B8C7; -fx-text-fill: #101D35; -fx-cursor: hand;";
    private static final String SECILI_RENK = KOLTUK_TABAN + "-fx-background-color: #19B8C7; -fx-border-color: #139AA7; -fx-text-fill: white;";
    private static final String SECILI = SECILI_RENK + "-fx-effect: dropshadow(three-pass-box, rgba(25,184,199,0.55), 10, 0, 0, 2);";

    private boolean ilkKaydirmaYapildi = false;

    @FXML
    public void initialize() {
        Tema.hover(btnIlerle, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
        Tema.hover(btnIptal, Tema.BTN_IKINCIL, Tema.BTN_IKINCIL_UZERINDE);
        btnIlerle.setDisable(true); // koltuk seçilince açılır

        cinsiyetStili();
        rbErkek.selectedProperty().addListener((o, a, b) -> { cinsiyetStili(); Tema.hataGizle(lblHata); });
        rbKadin.selectedProperty().addListener((o, a, b) -> { cinsiyetStili(); Tema.hataGizle(lblHata); });

        kutuAciklama.getChildren().addAll(
                new HBox(18, aciklama(BOS_EKONOMI, "Boş (Ekonomi)"), aciklama(BOS_BUSINESS, "Boş (Business)")),
                new HBox(18, aciklama(DOLU_ERKEK, "Dolu (Erkek)"), aciklama(DOLU_KADIN, "Dolu (Kadın)")),
                aciklama(SECILI_RENK, "Sizin seçiminiz"));

        // Harita ilk açıldığında koltukların başladığı yere kaydır (uçağın burnu yukarıda kalır)
        haritaKutusu.heightProperty().addListener((o, eski, yeni) -> ilkKaydirma());
    }

    public void ucusBilgisiniAl(Ucus ucus) {
        this.secilenUcus = ucus;
        lblUcusBilgi.setText(ucus.getUcusNo() + "  ·  " + Tema.rota(ucus));
        lblUcusBilgi.setTooltip(new Tooltip(Tema.havalimaniAdlari(ucus)));
        lblUcusTarih.setText(ucus.getTarihSaat() + "  ·  " + ucus.getBosKoltukSayisi() + " boş koltuk");
        koltuklariCiz();
    }

    private void koltuklariCiz() {
        gridKoltuklar.getChildren().clear();

        // En üstte A, B, C (Sol) ve D, E, F (Sağ) harfleri
        String[] harfler = {"A", "B", "C", "", "D", "E", "F"};
        for (int i = 0; i < harfler.length; i++) {
            if (harfler[i].isEmpty()) continue;
            Label lblHarf = new Label(harfler[i]);
            lblHarf.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748B; -fx-font-size: 13px;");
            lblHarf.setPrefWidth(KOLTUK_EN);
            lblHarf.setAlignment(Pos.CENTER);
            gridKoltuklar.add(lblHarf, i, 0);
        }

        // Orta koridordaki yürüme yolu (Sıra numaraları)
        for (int i = 1; i <= 10; i++) {
            Label lblSira = new Label(String.valueOf(i));
            lblSira.setStyle("-fx-font-weight: bold; -fx-text-fill: #94A3B8; -fx-font-size: 12px;");
            lblSira.setPrefWidth(30);
            lblSira.setAlignment(Pos.CENTER);
            gridKoltuklar.add(lblSira, 3, i);
        }

        for (Koltuk k : secilenUcus.getKoltuklar()) {
            Button btn = new Button(k.getKoltukNo());
            btn.setMinSize(KOLTUK_EN, KOLTUK_BOY);
            btn.setPrefSize(KOLTUK_EN, KOLTUK_BOY);
            btn.setMaxSize(KOLTUK_EN, KOLTUK_BOY);
            btn.setStyle(koltukStili(k, false, false));

            if (!k.isMusaitMi()) {
                btn.setDisable(true);
                btn.setTooltip(new Tooltip(k.getKoltukNo() + "  ·  Dolu"));
            } else {
                btn.setOnAction(e -> koltukSecildi(btn, k));
                btn.hoverProperty().addListener((o, a, ustunde) ->
                        btn.setStyle(koltukStili(k, btn == secilenKoltukButonu, ustunde)));
                btn.setTooltip(new Tooltip(k.getKoltukNo() + "  ·  " + k.getKoltukSinifi().getTurAdi() + "  ·  "
                        + Tema.fiyat(k.getKoltukSinifi().fiyatHesapla(secilenUcus.getTemelFiyat()))));
            }

            String no = k.getKoltukNo();
            int satir = Integer.parseInt(no.substring(0, no.length() - 1));
            char harf = no.charAt(no.length() - 1);
            int sutun = harf - 'A';

            if (sutun >= 3) sutun++;

            gridKoltuklar.add(btn, sutun, satir);
        }
    }

    private void koltukSecildi(Button tiklananButon, Koltuk k) {
        Button onceki = secilenKoltukButonu;
        Koltuk oncekiKoltuk = secilenKoltuk;

        secilenKoltukButonu = tiklananButon;
        secilenKoltuk = k;

        // Önceki koltuk eski rengine döner, yeni seçilen turkuaz yanar
        if (onceki != null && oncekiKoltuk != null) onceki.setStyle(koltukStili(oncekiKoltuk, false, false));
        tiklananButon.setStyle(koltukStili(k, true, false));

        lblSecilenKoltuk.setText(k.getKoltukNo());
        lblSinif.setText(k.getKoltukSinifi().getTurAdi() + " Sınıfı");
        lblFiyat.setText(Tema.fiyat(k.getKoltukSinifi().fiyatHesapla(secilenUcus.getTemelFiyat())));
        btnIlerle.setDisable(false);
        Tema.hataGizle(lblHata);
    }

    // ---- Sadece görünüm ----

    private static String koltukStili(Koltuk k, boolean secili, boolean uzerinde) {
        if (!k.isMusaitMi()) {
            if ("ERKEK".equals(k.getCinsiyet())) return DOLU_ERKEK;
            if ("KADIN".equals(k.getCinsiyet())) return DOLU_KADIN;
            return DOLU_DIGER;
        }
        if (secili) return SECILI;
        if (uzerinde) return UZERINDE;
        return k.getKoltukSinifi() instanceof BusinessBileti ? BOS_BUSINESS : BOS_EKONOMI;
    }

    private void cinsiyetStili() {
        rbErkek.setStyle(cinsiyetSecenegi(rbErkek.isSelected(), "#2563EB"));
        rbKadin.setStyle(cinsiyetSecenegi(rbKadin.isSelected(), "#DB2777"));
    }

    private static String cinsiyetSecenegi(boolean secili, String renk) {
        return "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + renk + "; -fx-padding: 11 12;"
                + "-fx-background-radius: 10; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-cursor: hand;"
                + (secili ? "-fx-background-color: #E8F8FA; -fx-border-color: #19B8C7;"
                          : "-fx-background-color: #F4F7FB; -fx-border-color: #D5DEEA;");
    }

    private static HBox aciklama(String koltukStili, String yazi) {
        Region ornek = new Region();
        ornek.setMinSize(18, 20);
        ornek.setMaxSize(18, 20);
        ornek.setStyle(koltukStili);
        Label l = new Label(yazi);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
        HBox h = new HBox(8, ornek, l);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setMinWidth(125);
        return h;
    }

    private void ilkKaydirma() {
        double icerik = haritaKutusu.getHeight();
        double gorunen = kaydirmaHarita.getViewportBounds().getHeight();
        if (ilkKaydirmaYapildi || icerik <= 0 || gorunen <= 0 || icerik <= gorunen) return;
        // Koltuk ızgarası haritada dikey olarak ortalı; ızgaranın üstünü görünür alanın başına getir
        double izgaraUst = (icerik - gridKoltuklar.prefHeight(-1)) / 2;
        kaydirmaHarita.setVvalue(Math.max(0, Math.min(1, (izgaraUst - 16) / (icerik - gorunen))));
        ilkKaydirmaYapildi = true;
    }

    // ---- Mevcut ekran geçişleri ----

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ana-ekran.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void yolcuFormunaGit(ActionEvent event) {
        if (secilenKoltuk == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setHeaderText(null);
            alert.setContentText("Lütfen ilerlemeden önce bir koltuk seçiniz.");
            alert.showAndWait();
            return;
        }

        String cinsiyet = rbErkek.isSelected() ? "ERKEK" : "KADIN";
        String no = secilenKoltuk.getKoltukNo();
        String sira = no.substring(0, no.length() - 1);
        char harf = no.charAt(no.length() - 1);
        for (char yan : new char[]{(char) (harf - 1), (char) (harf + 1)}) {
            boolean koridor = (harf == 'C' && yan == 'D') || (harf == 'D' && yan == 'C');
            Koltuk k = secilenUcus.koltukBul(sira + yan);
            if (!koridor && k != null && !k.isMusaitMi() && !cinsiyet.equals(k.getCinsiyet())) {
                Tema.hataGoster(lblHata, "Yan koltukta farklı cinsiyette yolcu var, başka koltuk seçin.");
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/yolcu-ekran.fxml"));
            Parent root = loader.load();
            YolcuController yolcuController = loader.getController();

            if (yolcuController != null) {
                yolcuController.bilgileriAl(secilenUcus, secilenKoltuk);
                yolcuController.setCinsiyet(cinsiyet);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
