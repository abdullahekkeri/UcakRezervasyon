package com.example.ucakrezervasyon;

public class Yolcu implements java.io.Serializable {
    private String ad;
    private String soyad;
    private String eposta;
    private String telefon;
    private String kimlikNo;

    public Yolcu(String ad, String soyad, String eposta, String telefon, String kimlikNo) {
        // Basit doğrulamalar
        if (ad == null || ad.trim().isEmpty() || soyad == null || soyad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad ve soyad boş bırakılamaz.");
        }
        // E-posta formatında en azından bir @ işareti arıyoruz
        if (eposta != null && !eposta.contains("@")) {
            throw new IllegalArgumentException("Geçersiz e-posta formatı.");
        }

        this.ad = ad;
        this.soyad = soyad;
        this.eposta = eposta;
        this.telefon = telefon;
        this.kimlikNo = kimlikNo;
    }

    // Getter Metotları
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getEposta() { return eposta; }
    public String getTelefon() { return telefon; }
    public String getKimlikNo() { return kimlikNo; }

    public String getTamAd() {
        return ad + " " + soyad;
    }
}