package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;

public class YolcuController {

    @FXML private Label lblUzet;
    @FXML private TextField txtAd;
    @FXML private TextField txtSoyad;
    @FXML private TextField txtKimlik;
    @FXML private TextField txtEposta;
    @FXML private TextField txtTelefon;
    @FXML private ComboBox<String> cmbBagaj;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private Label lblOzetRota;
    @FXML private Label lblOzetUcus;
    @FXML private Label lblOzetKoltuk;
    @FXML private Label lblOzetCinsiyet;
    @FXML private Label lblOzetBilet;
    @FXML private Label lblOzetBagaj;
    @FXML private Label lblHata;
    @FXML private Button btnTamamla;
    @FXML private Button btnIptal;

    private Ucus secilenUcus;
    private Koltuk secilenKoltuk;
    private String cinsiyet;

    @FXML
    public void initialize() {
        Tema.girdi(txtAd, "Adınız");
        Tema.girdi(txtSoyad, "Soyadınız");
        Tema.girdi(txtKimlik, "11 haneli kimlik numarası");
        Tema.girdi(txtEposta, "ornek@mail.com");
        Tema.girdi(txtTelefon, "05XXXXXXXXX");
        Tema.secimKutusu(cmbBagaj);
        Tema.hover(btnTamamla, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);
        Tema.hover(btnIptal, Tema.BTN_IKINCIL, Tema.BTN_IKINCIL_UZERINDE);

        // Kimlik ve telefona sadece rakam, en fazla 11 hane (asıl kontrol rezervasyonTamamla() içinde)
        txtKimlik.setTextFormatter(new TextFormatter<String>(d -> d.getControlNewText().matches("\\d{0,11}") ? d : null));
        txtTelefon.setTextFormatter(new TextFormatter<String>(d -> d.getControlNewText().matches("\\d{0,11}") ? d : null));

        // Kullanıcı yazmaya başlayınca eski hata mesajı kaybolur
        for (TextField t : new TextField[]{txtAd, txtSoyad, txtKimlik, txtEposta, txtTelefon}) {
            t.textProperty().addListener((o, eski, yeni) -> Tema.hataGizle(lblHata));
        }
    }

    public void setCinsiyet(String cinsiyet) {
        this.cinsiyet = cinsiyet;
        lblOzetCinsiyet.setText("ERKEK".equals(cinsiyet) ? "Erkek" : "KADIN".equals(cinsiyet) ? "Kadın" : "-");
    }

    public void bilgileriAl(Ucus ucus, Koltuk koltuk) {
        this.secilenUcus = ucus;
        this.secilenKoltuk = koltuk;

        cmbBagaj.getItems().addAll("15 KG (Ücretsiz)", "25 KG (+250 TL)", "40 KG (+500 TL)");
        cmbBagaj.setValue("15 KG (Ücretsiz)");
        cmbBagaj.setOnAction(e -> ozetiGuncelle());

        ozetiGuncelle();

        // Hesap bilgilerini hazır getir, istenirse değiştirilebilir
        Kullanici k = RezervasyonYonetici.getInstance().getAktif();
        String tam = k.getAdSoyad().trim();
        int bosluk = tam.lastIndexOf(' ');
        txtAd.setText(bosluk > 0 ? tam.substring(0, bosluk) : tam);
        txtSoyad.setText(bosluk > 0 ? tam.substring(bosluk + 1) : "");
        if (k.getEposta().contains("@")) txtEposta.setText(k.getEposta());
        if (k.getTelefon().matches("\\d{11}")) txtTelefon.setText(k.getTelefon());
    }

    private void ozetiGuncelle() {
        // Hata buradaydı: .doubleValue() eklenerek tip uyuşmazlığı güvenle çözüldü
        double biletFiyati = secilenKoltuk.getKoltukSinifi().fiyatHesapla(secilenUcus.getTemelFiyat()).doubleValue();
        double bagajFiyati = 0;

        if (cmbBagaj.getValue() != null) {
            if (cmbBagaj.getValue().contains("250")) bagajFiyati = 250;
            else if (cmbBagaj.getValue().contains("500")) bagajFiyati = 500;
        }

        // Özet kartı (sadece görünüm)
        lblOzetRota.setText(Tema.rota(secilenUcus));
        lblOzetRota.setWrapText(true);
        lblOzetRota.setTooltip(new Tooltip(Tema.havalimaniAdlari(secilenUcus)));
        lblOzetUcus.setText(secilenUcus.getUcusNo() + "  ·  " + secilenUcus.getTarihSaat());
        lblOzetKoltuk.setText(secilenKoltuk.getKoltukNo() + " (" + secilenKoltuk.getKoltukSinifi().getTurAdi() + ")");
        lblOzetBilet.setText(Tema.fiyat(biletFiyati));
        lblOzetBagaj.setText(bagajFiyati == 0 ? "Ücretsiz" : "+" + Tema.fiyat(bagajFiyati));
        lblUzet.setText(Tema.fiyat(biletFiyati + bagajFiyati));
    }

    @FXML
    public void rezervasyonTamamla(ActionEvent event) {
        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String kimlik = txtKimlik.getText().trim();
        String eposta = txtEposta.getText().trim();
        String telefon = txtTelefon.getText().trim();
        String secilenBagaj = cmbBagaj.getValue();

        if (ad.isEmpty() || soyad.isEmpty() || kimlik.isEmpty() || eposta.isEmpty() || telefon.isEmpty() || secilenBagaj == null) {
            hataGoster("Lütfen tüm alanları ve bagaj seçiminizi eksiksiz doldurunuz."); return;
        }
        if (!kimlik.matches("\\d{11}")) {
            hataGoster("T.C. Kimlik numarası tam 11 haneli olmalı ve sadece rakamlardan oluşmalıdır."); return;
        }
        if (!telefon.matches("\\d{11}")) {
            hataGoster("Telefon numarası tam 11 haneli olmalı ve sadece rakamlardan oluşmalıdır."); return;
        }
        if (!eposta.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            hataGoster("Lütfen geçerli bir e-posta adresi giriniz."); return;
        }

        try {
            double bagajFiyati = 0;
            if (secilenBagaj.contains("250")) bagajFiyati = 250;
            else if (secilenBagaj.contains("500")) bagajFiyati = 500;

            Yolcu yolcu = new Yolcu(ad, soyad, eposta, telefon, kimlik);
            RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
            Rezervasyon yeniRzv = yonetici.rezervasyonOlustur(yolcu, secilenUcus, secilenKoltuk, secilenBagaj, bagajFiyati, cinsiyet);
            Bilet kesilenBilet = new Bilet(yeniRzv);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/bilet-ekran.fxml"));
            Parent root = loader.load();

            BiletController biletController = loader.getController();
            biletController.biletBilgileriniYukle(kesilenBilet);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            hataGoster("Sistemsel bir hata oluştu: " + e.getMessage());
        }
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/ana-ekran.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Hatalar pencere açmadan özet kartında, butonun hemen üstünde gösterilir
    private void hataGoster(String mesaj) {
        Tema.hataGoster(lblHata, mesaj);
    }
}
