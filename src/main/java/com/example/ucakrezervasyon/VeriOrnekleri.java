package com.example.ucakrezervasyon;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VeriOrnekleri {

    private static String gun(int ileri) {
        return java.time.LocalDate.now().plusDays(ileri).format(
                java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.forLanguageTag("tr")));
    }

    public static List<Ucus> ornekUcuslariYukle() {
        List<Ucus> ucuslar = new ArrayList<>();

        // Fiyatlar BigDecimal formatına çevrildi
        Ucus ucus1 = new Ucus("TK101", "İstanbul", "Ankara", gun(3) + " 10:00", BigDecimal.valueOf(1500.0));
        koltuklariDoldur(ucus1);
        ucuslar.add(ucus1);

        Ucus ucus2 = new Ucus("TK102", "İzmir", "Antalya", gun(4) + " 14:30", BigDecimal.valueOf(1200.0));
        koltuklariDoldur(ucus2);
        ucuslar.add(ucus2);

        return ucuslar;
    }

    static void koltuklariDoldur(Ucus ucus) {
        BiletTuru ekonomi = new EkonomiBileti();
        BiletTuru business = new BusinessBileti();

        // Business Sınıfı Koltuklar
        for (int sira = 1; sira <= 2; sira++) {
            for (char harf = 'A'; harf <= 'F'; harf++) {
                ucus.koltukEkle(new Koltuk(sira + String.valueOf(harf), business));
            }
        }

        // Ekonomi Sınıfı Koltuklar
        for (int sira = 3; sira <= 10; sira++) {
            for (char harf = 'A'; harf <= 'F'; harf++) {
                ucus.koltukEkle(new Koltuk(sira + String.valueOf(harf), ekonomi));
            }
        }

        // Sabit Test Dolulukları
        Koltuk dolu1 = ucus.koltukBul("1A");
        if(dolu1 != null) dolu1.rezerveEt("ERKEK");

        Koltuk dolu2 = ucus.koltukBul("5C");
        if(dolu2 != null) dolu2.rezerveEt("KADIN");
    }
}