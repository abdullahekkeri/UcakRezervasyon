package com.example.ucakrezervasyon;

public class Rezervasyon implements java.io.Serializable {
    private String rezervasyonNo;
    private Yolcu yolcu;
    private Ucus ucus;
    private Koltuk koltuk;
    private double toplamFiyat;
    private String durum;
    private String bagaj;
    private String sahip;

    public String getSahip() { return sahip; }
    public void setSahip(String sahip) { this.sahip = sahip; }

    public Rezervasyon(String rezervasyonNo, Yolcu yolcu, Ucus ucus, Koltuk koltuk, String bagaj, double bagajFiyati) {
        this.rezervasyonNo = rezervasyonNo;
        this.yolcu = yolcu;
        this.ucus = ucus;
        this.koltuk = koltuk;
        this.bagaj = bagaj;

        // Hata buradaydı: .doubleValue() eklenerek tip uyuşmazlığı giderildi
        this.toplamFiyat = koltuk.getKoltukSinifi().fiyatHesapla(ucus.getTemelFiyat()).doubleValue() + bagajFiyati;
        this.durum = "ONAYLANDI";
    }

    public void iptalEt() {
        if (durum.equals("IPTAL_EDILDI")) {
            throw new IllegalStateException("Bu rezervasyon zaten iptal edilmiş.");
        }
        this.durum = "IPTAL_EDILDI";
        this.koltuk.iptalEt();
    }

    public String getRezervasyonNo() { return rezervasyonNo; }
    public Yolcu getYolcu() { return yolcu; }
    public Ucus getUcus() { return ucus; }
    public Koltuk getKoltuk() { return koltuk; }
    public double getToplamFiyat() { return toplamFiyat; }
    public String getDurum() { return durum; }
    public String getBagaj() { return bagaj; }
}