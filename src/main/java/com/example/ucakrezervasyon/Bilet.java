package com.example.ucakrezervasyon;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Bilet {
    private String biletNo;
    private Rezervasyon rezervasyon; // Bilete ait rezervasyon bilgisi (Composition)
    private String duzenlenmeTarihi;

    public Bilet(Rezervasyon rezervasyon) {
        // İptal edilmiş bir rezervasyona bilet oluşturulamaz. Kapsülleme ve iş kuralı güvenliği.
        if (!rezervasyon.getDurum().equals("ONAYLANDI")) {
            throw new IllegalStateException("Sadece onaylanmış rezervasyonlar için bilet oluşturulabilir.");
        }

        // Benzersiz (Unique) bilet numarası oluşturuyoruz. UUID bunun için en profesyonel yoldur.
        // Çok uzun olmasın diye sadece ilk 8 karakterini alıyoruz ve B- harfi ekliyoruz.
        this.biletNo = "B-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.rezervasyon = rezervasyon;

        // Bileti oluşturduğumuz anın tarih ve saatini alıyoruz.
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        this.duzenlenmeTarihi = LocalDateTime.now().format(dtf);
    }

    public String getBiletNo() { return biletNo; }
    public Rezervasyon getRezervasyon() { return rezervasyon; }
    public String getDuzenlenmeTarihi() { return duzenlenmeTarihi; }
}