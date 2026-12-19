package com.example.ucakrezervasyon;

public class Kullanici implements java.io.Serializable {
    private static final long serialVersionUID = -5948421990473923719L; // eski kayıtlar okunabilsin
    private String eposta, telefon;

    public void iletisimAyarla(String eposta, String telefon) {
        this.eposta = eposta;
        this.telefon = telefon;
    }
    public String getEposta() { return eposta == null ? "Kayıtlı değil" : eposta; }
    public String getTelefon() { return telefon == null ? "Kayıtlı değil" : telefon; }

    private final String kullaniciAdi, sifre, adSoyad;

    public Kullanici(String kullaniciAdi, String sifre, String adSoyad) {
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.adSoyad = adSoyad;
    }

    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getAdSoyad() { return adSoyad; }
    public boolean sifreDogruMu(String s) { return sifre.equals(s); }
    public boolean isAdmin() { return kullaniciAdi.equals("admin"); }
}