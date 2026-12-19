package com.example.ucakrezervasyon;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class UcusController {

    @FXML
    private TableView<Ucus> tableUcuslar;

    // Görünüm için eklenen alanlar (iş mantığı yok)
    @FXML private TableColumn<Ucus, Ucus> colUcus;
    @FXML private TableColumn<Ucus, Ucus> colRota;
    @FXML private TableColumn<Ucus, Ucus> colTarih;
    @FXML private TableColumn<Ucus, Ucus> colSaat;
    @FXML private TableColumn<Ucus, Ucus> colKoltuk;
    @FXML private TableColumn<Ucus, Ucus> colEkonomi;
    @FXML private TableColumn<Ucus, Ucus> colBusiness;
    @FXML private Label lblRota;
    @FXML private Label lblOzet;
    @FXML private Label lblSecim;
    @FXML private Button btnYeniArama;
    @FXML private Button btnIlerle;

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final DateTimeFormatter TARIH_SAAT = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm", TR);
    // Fiyatlar bilet türü sınıflarının kendi hesabıyla gösterilir (polimorfizm)
    private static final BiletTuru EKONOMI = new EkonomiBileti();
    private static final BiletTuru BUSINESS = new BusinessBileti();

    @FXML
    public void initialize() {
        tabloyuHazirla();
        Tema.hover(btnYeniArama, Tema.BTN_IKINCIL, Tema.BTN_IKINCIL_UZERINDE);
        Tema.hover(btnIlerle, Tema.BTN_ANA, Tema.BTN_ANA_UZERINDE);

        // Uçuş seçilmeden "İlerle" butonu pasif; seçilince alt çubukta özet görünür
        btnIlerle.disableProperty().bind(tableUcuslar.getSelectionModel().selectedItemProperty().isNull());
        tableUcuslar.getSelectionModel().selectedItemProperty().addListener((o, eski, u) -> {
            lblSecim.setText(u == null ? "Henüz bir uçuş seçmediniz"
                    : u.getUcusNo() + "  ·  " + Tema.rota(u)
                      + "  ·  " + u.getTarihSaat() + "  ·  " + Tema.fiyat(u.getTemelFiyat()) + "'den");
        });
    }

    public void aramaSonuclariniYukle(List<Ucus> ucuslar) {
        ObservableList<Ucus> gozlenebilirListe = FXCollections.observableArrayList(ucuslar);
        tableUcuslar.setItems(gozlenebilirListe);
        // Varsayılan sıralama: en yakın tarih üstte (kullanıcı başlığa tıklayarak değiştirebilir)
        colTarih.setSortType(TableColumn.SortType.ASCENDING);
        tableUcuslar.getSortOrder().setAll(colTarih);
        tableUcuslar.sort();
        baslikBilgisiniYaz(ucuslar);
    }

    // ---- Sadece görünüm ----

    private void baslikBilgisiniYaz(List<Ucus> ucuslar) {
        if (ucuslar.isEmpty()) return;
        Ucus ilk = ucuslar.get(0);
        boolean tekRota = ucuslar.stream().allMatch(u -> Tema.rota(u).equals(Tema.rota(ilk)));
        if (tekRota) {
            lblRota.setText(Tema.rota(ilk).replace(" → ", "  →  "));
            lblRota.setTooltip(new Tooltip(Tema.havalimaniAdlari(ilk)));
        }

        String ilkGun = gunKismi(ilk.getTarihSaat());
        boolean tekGun = ucuslar.stream().allMatch(u -> gunKismi(u.getTarihSaat()).equals(ilkGun));
        lblOzet.setText(ucuslar.size() + " uçuş bulundu  ·  " + (tekGun ? ilkGun : "Tüm tarihler")
                + "  ·  Bir uçuş seçip koltuk seçimine ilerleyin.");
    }

    private static String gunKismi(String tarihSaat) {
        int son = tarihSaat.lastIndexOf(' ');
        return son > 0 ? tarihSaat.substring(0, son) : tarihSaat;
    }

    private static LocalDateTime zaman(Ucus u) {
        try {
            return LocalDateTime.parse(u.getTarihSaat(), TARIH_SAAT);
        } catch (Exception e) {
            return null;
        }
    }

    private void tabloyuHazirla() {
        tableUcuslar.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-font-size: 14px;"
                + "-fx-table-cell-border-color: transparent; -fx-selection-bar: #E8F8FA; -fx-selection-bar-non-focused: #E8F8FA;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        tableUcuslar.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        sutun(colUcus, 110, u -> ikiSatir(u.getUcusNo(), "SkyWay"),
                Comparator.comparing(Ucus::getUcusNo));
        sutun(colRota, 230, this::rotaGorunumu,
                Comparator.comparing(Tema::rota));
        sutun(colTarih, 170, u -> {
                    LocalDateTime z = zaman(u);
                    return z == null ? ikiSatir(u.getTarihSaat(), "")
                            : ikiSatir(gunKismi(u.getTarihSaat()), z.getDayOfWeek().getDisplayName(TextStyle.FULL, TR));
                },
                Comparator.comparing(UcusController::zaman, Comparator.nullsLast(Comparator.naturalOrder())));
        sutun(colSaat, 90, u -> {
                    Label l = new Label(u.getTarihSaat().substring(u.getTarihSaat().lastIndexOf(' ') + 1));
                    l.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
                    return l;
                },
                Comparator.comparing(u -> u.getTarihSaat().substring(u.getTarihSaat().lastIndexOf(' ') + 1)));
        sutun(colKoltuk, 120, this::koltukRozeti,
                Comparator.comparingInt(Ucus::getBosKoltukSayisi));
        sutun(colEkonomi, 130, u -> fiyatEtiketi(EKONOMI.fiyatHesapla(u.getTemelFiyat()), Tema.LACIVERT),
                Comparator.comparing(Ucus::getTemelFiyat));
        sutun(colBusiness, 130, u -> fiyatEtiketi(BUSINESS.fiyatHesapla(u.getTemelFiyat()), "#7C5CBF"),
                Comparator.comparing(Ucus::getTemelFiyat));

        // Satır görünümü: seçili satır turkuaz kenarlı, fare üzerinde hafif gri; çift tıklama ile ilerle
        tableUcuslar.setRowFactory(tv -> {
            TableRow<Ucus> satir = new TableRow<>();
            // Katmanlı arka plan: alt çizgi + (seçiliyse) soldaki turkuaz şerit + satır rengi
            Runnable stil = () -> {
                if (satir.isEmpty()) satir.setStyle("-fx-background-color: white;");
                else if (satir.isSelected()) satir.setStyle("-fx-background-color: #EEF2F7, " + Tema.TURKUAZ + ", #E8F8FA;"
                        + "-fx-background-insets: 0, 0 0 1 0, 0 0 1 4; -fx-cursor: hand;");
                else satir.setStyle("-fx-background-color: #EEF2F7, " + (satir.isHover() ? "#F8FAFC" : "white") + ";"
                        + "-fx-background-insets: 0, 0 0 1 0; -fx-cursor: hand;");
            };
            satir.selectedProperty().addListener((o, a, b) -> stil.run());
            satir.hoverProperty().addListener((o, a, b) -> stil.run());
            satir.emptyProperty().addListener((o, a, b) -> stil.run());
            stil.run();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) koltukSecimineGit(new ActionEvent(tableUcuslar, null));
            });
            return satir;
        });

        // Sütun başlıkları (CSS dosyası olmadan): JavaFX başlıkları ilk çizimde oluşturur,
        // bu yüzden her yerleşimden (layout) sonra satır içi stil verilir. Aynı stil tekrar verilince değişiklik olmaz.
        tableUcuslar.needsLayoutProperty().addListener((o, eski, gerekli) -> {
            if (!gerekli) basliklariBicimlendir();
        });
    }

    private void basliklariBicimlendir() {
        Node arka = tableUcuslar.lookup(".column-header-background");
        if (arka != null) arka.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10 10 0 0;");
        Node dolgu = tableUcuslar.lookup(".filler");
        if (dolgu != null) dolgu.setStyle("-fx-background-color: transparent;");
        for (Node baslik : tableUcuslar.lookupAll(".column-header")) {
            baslik.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 12 0 12 12;");
        }
        for (Node etiket : tableUcuslar.lookupAll(".column-header .label")) {
            etiket.setStyle("-fx-text-fill: #68758A; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center-left;");
        }
    }

    private void sutun(TableColumn<Ucus, Ucus> s, double genislik, Function<Ucus, Node> gorunum, Comparator<Ucus> siralama) {
        s.setPrefWidth(genislik);
        s.setCellValueFactory(h -> new ReadOnlyObjectWrapper<>(h.getValue()));
        s.setComparator(siralama);
        s.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Ucus u, boolean bos) {
                super.updateItem(u, bos);
                setText(null);
                setGraphic(bos || u == null ? null : gorunum.apply(u));
                setAlignment(Pos.CENTER_LEFT);
                setStyle("-fx-padding: 0 0 0 12; -fx-background-color: transparent; -fx-border-color: transparent;");
            }
        });
    }

    private static VBox ikiSatir(String ust, String alt) {
        Label u = new Label(ust);
        u.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";");
        Label a = new Label(alt);
        a.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");
        VBox v = new VBox(2, u, a);
        v.setAlignment(Pos.CENTER_LEFT);
        return v;
    }

    // Üstte şehirler, altta IATA kodları (rozet); fare ile üzerine gelince tam havalimanı adları
    private VBox rotaGorunumu(Ucus u) {
        String stil = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Tema.LACIVERT + ";";
        Label k = new Label(u.getKalkisSehri());
        Label v = new Label(u.getVarisSehri());
        k.setStyle(stil);
        v.setStyle(stil);
        SVGPath ok = new SVGPath();
        ok.setContent("M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z");
        ok.setStyle("-fx-fill: " + Tema.TURKUAZ + ";");
        ok.setScaleX(0.65);
        ok.setScaleY(0.65);
        HBox h = new HBox(4, k, new Group(ok), v);
        h.setAlignment(Pos.CENTER_LEFT);
        Label kodOk = new Label("→");
        kodOk.setStyle("-fx-font-size: 11px; -fx-text-fill: " + Tema.METIN_IKINCIL + ";");
        HBox kodlar = new HBox(4, Tema.kodRozeti(u.getKalkisKodu()), kodOk, Tema.kodRozeti(u.getVarisKodu()));
        kodlar.setAlignment(Pos.CENTER_LEFT);
        boolean kodVar = u.getKalkisKodu() != null && u.getVarisKodu() != null;
        kodlar.setVisible(kodVar);
        kodlar.setManaged(kodVar);
        VBox kutu = new VBox(2, h, kodlar);
        kutu.setAlignment(Pos.CENTER_LEFT);
        Tooltip.install(kutu, new Tooltip(Tema.havalimaniAdlari(u)));
        return kutu;
    }

    private Label koltukRozeti(Ucus u) {
        int bos = u.getBosKoltukSayisi();
        String renk = bos > 20 ? "-fx-background-color: #E7F6EF; -fx-text-fill: #248A60;"
                : bos >= 10 ? "-fx-background-color: #FEF3E2; -fx-text-fill: #B7791F;"
                : "-fx-background-color: #FDECEC; -fx-text-fill: #B83737;";
        Label l = new Label(bos + " koltuk");
        l.setStyle(renk + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 4 10;");
        return l;
    }

    private static Label fiyatEtiketi(BigDecimal tutar, String renk) {
        Label l = new Label(Tema.fiyat(tutar));
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + renk + ";");
        return l;
    }

    // ---- Mevcut ekran geçişleri ----

    @FXML
    public void geriDon(ActionEvent event) {
        ekranDegistir(event, "/fxml/ana-ekran.fxml");
    }

    @FXML
    public void koltukSecimineGit(ActionEvent event) {
        Ucus secilenUcus = tableUcuslar.getSelectionModel().getSelectedItem();

        if (secilenUcus == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Seçim Yapılmadı");
            alert.setHeaderText(null);
            alert.setContentText("Lütfen işleme devam etmek için listeden bir uçuş seçiniz.");
            alert.showAndWait();
            return;
        }

        try {
            // Ekrana geçişi başlatıyoruz
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/koltuk-ekran.fxml"));
            Parent root = loader.load();

            KoltukController koltukController = loader.getController();

            // Controller null dönüyorsa fxml ile class bağlantısı kopuktur
            if (koltukController == null) {
                throw new Exception("KoltukController sınıfı fxml dosyasına bağlanamamış! fx:controller özelliğini kontrol edin.");
            }

            koltukController.ucusBilgisiniAl(secilenUcus);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();

        } catch (Exception e) {
            System.err.println("--- KRİTİK HATA LOGU BAŞLANGICI ---");
            e.printStackTrace();
            System.err.println("--- KRİTİK HATA LOGU BİTİŞİ ---");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Ekran Geçiş Hatası");
            alert.setContentText("Koltuk ekranı yüklenemedi. Lütfen tekrar deneyin.\nHata Detayı: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void ekranDegistir(ActionEvent event, String fxmlYolu) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlYolu));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Tema.ekranaGec(stage, root);
            stage.show();
        } catch (IOException e) {
            System.err.println("Ekran değiştirilirken hata oluştu: " + fxmlYolu);
            e.printStackTrace();
        }
    }
}
