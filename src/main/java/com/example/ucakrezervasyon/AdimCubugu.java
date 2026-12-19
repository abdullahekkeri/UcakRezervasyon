package com.example.ucakrezervasyon;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Rezervasyon adımlarını gösteren çubuk: Uçuş → Koltuk → Yolcu Bilgileri → Bilet.
 * FXML içinde doğrudan kullanılabilir:  <AdimCubugu aktif="1"/>
 * Tamamlanan adımlar tik, aktif adım turkuaz, sonraki adımlar gri görünür. Sadece görseldir.
 */
public class AdimCubugu extends HBox {

    private static final String[] ADIMLAR = {"Uçuş Seçimi", "Koltuk Seçimi", "Yolcu Bilgileri", "Bilet"};
    private int aktif = 1;

    public AdimCubugu() {
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setMaxWidth(760);
        ciz();
    }

    public void setAktif(int aktif) {
        this.aktif = aktif;
        ciz();
    }

    public int getAktif() {
        return aktif;
    }

    private void ciz() {
        getChildren().clear();
        for (int i = 1; i <= ADIMLAR.length; i++) {
            boolean bitti = i < aktif, simdiki = i == aktif;

            StackPane daire = new StackPane();
            daire.setMinSize(28, 28);
            daire.setMaxSize(28, 28);
            if (bitti) {
                daire.getChildren().add(Tema.onayIkonu("white"));
                daire.setStyle("-fx-background-color: " + Tema.TURKUAZ + "; -fx-background-radius: 14;");
            } else {
                Label no = new Label(String.valueOf(i));
                no.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: "
                        + (simdiki ? "white" : "rgba(255,255,255,0.75)") + ";");
                daire.getChildren().add(no);
                daire.setStyle(simdiki
                        ? "-fx-background-color: " + Tema.TURKUAZ + "; -fx-background-radius: 14;"
                        : "-fx-background-color: rgba(255,255,255,0.12); -fx-background-radius: 14;"
                          + "-fx-border-color: rgba(255,255,255,0.35); -fx-border-radius: 14;");
            }

            Label ad = new Label(ADIMLAR[i - 1]);
            ad.setStyle("-fx-font-size: 13px; -fx-font-weight: " + (simdiki ? "bold" : "normal") + "; -fx-text-fill: "
                    + (simdiki || bitti ? "white" : "rgba(255,255,255,0.7)") + ";");
            ad.setMinWidth(Region.USE_PREF_SIZE);

            HBox adim = new HBox(8, daire, ad);
            adim.setAlignment(Pos.CENTER_LEFT);
            getChildren().add(adim);

            if (i < ADIMLAR.length) {
                Region cizgi = new Region();
                cizgi.setMinHeight(2);
                cizgi.setPrefHeight(2);
                cizgi.setMaxHeight(2);
                cizgi.setMinWidth(20);
                HBox.setHgrow(cizgi, Priority.ALWAYS);
                cizgi.setStyle("-fx-background-color: " + (bitti ? Tema.TURKUAZ : "rgba(255,255,255,0.25)") + ";");
                getChildren().add(cizgi);
            }
        }
    }
}
