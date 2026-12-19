package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

public class BiletController {

    @FXML private Label lblBiletNo;
    @FXML private Label lblYolcuAd;
    @FXML private Label lblRota;
    @FXML private Label lblTarih;
    @FXML private Label lblUcusNo;
    @FXML private Label lblKoltuk;
    @FXML private Label lblPnr;
    @FXML private Label lblBagaj;
    @FXML private Label lblTutar;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private Label lblKalkis;
    @FXML private Label lblVaris;
    @FXML private Label lblKalkisAd;
    @FXML private Label lblVarisAd;
    @FXML private Label lblKimlik;
    @FXML private Label lblSinif;
    @FXML private Label lblSaat;
    @FXML private HBox kutuBarkod;
    @FXML private Button btnYeniBilet;
    @FXML private Button btnRezervasyonlar;

    @FXML
    public void initialize() {
        Tema.hover(btnYeniBilet, Tema.BTN_IKINCIL, Tema.BTN_IKINCIL_UZERINDE);
        Tema.hover(btnRezervasyonlar, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
    }

    private static void havalimaniYaz(Label kod, Label ad, String sehir, Havalimani h) {
        if (h == null) {
            kod.setText(sehir);
            ad.setText("");
            ad.setVisible(false);
            ad.setManaged(false);
        } else {
            kod.setText(h.getIataKodu());
            ad.setText(sehir + "\n" + h.getAd());
        }
    }

    public void biletBilgileriniYukle(Bilet bilet) {
        if (bilet != null && bilet.getRezervasyon() != null) {
            Rezervasyon rzv = bilet.getRezervasyon();
            Ucus ucus = rzv.getUcus();
            lblBiletNo.setText("Bilet No: " + bilet.getBiletNo());
            lblYolcuAd.setText(rzv.getYolcu().getTamAd());
            lblKimlik.setText("T.C. " + rzv.getYolcu().getKimlikNo());
            lblRota.setText(Tema.rota(ucus) + "  ·  PNR " + rzv.getRezervasyonNo());
            // Biniş kartı: büyük IATA kodu, altında şehir ve havalimanı adı (kodu olmayan eski uçuşta şehir adı)
            havalimaniYaz(lblKalkis, lblKalkisAd, ucus.getKalkisSehri(), ucus.getKalkisHavalimani());
            havalimaniYaz(lblVaris, lblVarisAd, ucus.getVarisSehri(), ucus.getVarisHavalimani());

            // "20 Aralık 2026 10:00" → tarih ve saat ayrı kutularda
            String tarihSaat = ucus.getTarihSaat();
            int bosluk = tarihSaat.lastIndexOf(' ');
            boolean saatVar = bosluk > 0 && tarihSaat.substring(bosluk + 1).matches("\\d{1,2}:\\d{2}");
            lblTarih.setText(saatVar ? tarihSaat.substring(0, bosluk) : tarihSaat);
            lblSaat.setText(saatVar ? tarihSaat.substring(bosluk + 1) : "-");

            lblUcusNo.setText(ucus.getUcusNo());
            lblSinif.setText(rzv.getKoltuk().getKoltukSinifi().getTurAdi());
            lblKoltuk.setText(rzv.getKoltuk().getKoltukNo());
            lblPnr.setText(rzv.getRezervasyonNo());

            lblBagaj.setText(rzv.getBagaj());
            lblTutar.setText(Tema.fiyat(rzv.getToplamFiyat()));

            barkodCiz(rzv.getRezervasyonNo());
        }
    }

    // Süs amaçlı barkod: aynı PNR hep aynı çizgileri verir
    private void barkodCiz(String pnr) {
        kutuBarkod.getChildren().clear();
        long tohum = pnr.hashCode();
        for (int i = 0; i < 34; i++) {
            tohum = tohum * 6364136223846793005L + 1442695040888963407L;
            int kalinlik = 1 + (int) ((tohum >>> 33) % 3);
            Region cubuk = new Region();
            cubuk.setMinWidth(kalinlik);
            cubuk.setMaxWidth(kalinlik);
            cubuk.setMaxHeight(Double.MAX_VALUE);
            cubuk.setStyle("-fx-background-color: #101D35;");
            Region bosluk = new Region();
            bosluk.setMinWidth(i % 4 == 3 ? 3 : 2);
            kutuBarkod.getChildren().addAll(cubuk, bosluk);
        }
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        ekranDegistir(event, "/fxml/ana-ekran.fxml");
    }

    @FXML
    public void rezervasyonlaraGit(ActionEvent event) {
        ekranDegistir(event, "/fxml/hesabim-ekran.fxml");
    }

    private void ekranDegistir(ActionEvent event, String fxmlYolu) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlYolu));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
