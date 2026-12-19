package com.example.ucakrezervasyon;

public class Koltuk implements java.io.Serializable {
    private String koltukNo;
    private BiletTuru koltukSinifi; // Eğer senin projende adı KoltukSinifi ise burayı ona göre değiştir
    private boolean musaitMi;
    private String cinsiyet; // "ERKEK", "KADIN" veya "BOS"

    public Koltuk(String koltukNo, BiletTuru koltukSinifi) {
        this.koltukNo = koltukNo;
        this.koltukSinifi = koltukSinifi;

        // --- GERÇEKÇİ UÇAK SİMÜLASYONU: RASTGELE DOLULUK ---
        // Uçaktaki koltukların %40'ı rastgele dolu gelsin
        if (Math.random() < 0.4) {
            this.musaitMi = false;
            // Dolu koltukların %50'si Erkek, %50'si Kadın olsun
            this.cinsiyet = (Math.random() < 0.5) ? "ERKEK" : "KADIN";
        } else {
            this.musaitMi = true;
            this.cinsiyet = "BOS";
        }
    }

    public String getKoltukNo() { return koltukNo; }
    public BiletTuru getKoltukSinifi() { return koltukSinifi; }

    public boolean isMusaitMi() { return musaitMi; }

    public void rezerveEt(String yolcuCinsiyeti) {
        this.musaitMi = false;
        this.cinsiyet = yolcuCinsiyeti;
    }

    public void iptalEt() {
        this.musaitMi = true;
        this.cinsiyet = "BOS";
    }

    public String getCinsiyet() { return cinsiyet; }
    public void setCinsiyet(String cinsiyet) { this.cinsiyet = cinsiyet; }
}