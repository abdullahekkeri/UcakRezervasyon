package com.example.ucakrezervasyon;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Ucus implements java.io.Serializable {
    private static final long serialVersionUID = 2593821736920549326L; // eski kayıtlar okunabilsin
    private String ucusNo;
    private String kalkisSehri;
    private String varisSehri;
    private String tarihSaat; // Basitlik adına String tutuyoruz, örn: "12 Kasım 2026, 14:30"
    private BigDecimal temelFiyat;

    // Havalimanı IATA kodları (ör. "SAW", "ESB"). Bu alanlar eklenmeden önce kaydedilmiş uçuşlarda boş gelir;
    // o durumda şehir adından ana havalimanı bulunur (bkz. getKalkisKodu). serialVersionUID sabit olduğu için
    // eski skyway.dat dosyası okunmaya devam eder.
    private String kalkisKodu;
    private String varisKodu;

    // Composition - Bir uçuşun birden çok koltuğu vardır
    private List<Koltuk> koltuklar;

    /** Havalimanı ile uçuş oluşturur: şehir adları havalimanından, kodlar IATA kodundan alınır. */
    public Ucus(String ucusNo, Havalimani kalkis, Havalimani varis, String tarihSaat, BigDecimal temelFiyat) {
        this(ucusNo, havalimaniKontrol(kalkis, varis).getSehir(), varis.getSehir(), tarihSaat, temelFiyat);
        this.kalkisKodu = kalkis.getIataKodu();
        this.varisKodu = varis.getIataKodu();
    }

    // Kapsülleme: havalimanları seçilmeli ve aynı olmamalı (aynı şehir kontrolünü mevcut kurucu yapar)
    private static Havalimani havalimaniKontrol(Havalimani kalkis, Havalimani varis) {
        if (kalkis == null || varis == null) {
            throw new IllegalArgumentException("Kalkış ve varış havalimanı seçilmelidir.");
        }
        if (kalkis.equals(varis)) {
            throw new IllegalArgumentException("Kalkış ve varış havalimanı aynı olamaz.");
        }
        return kalkis;
    }

    public Ucus(String ucusNo, String kalkisSehri, String varisSehri, String tarihSaat, BigDecimal temelFiyat) {
        // Kapsülleme ile hatalı veriyi engelleme
        if (kalkisSehri.equalsIgnoreCase(varisSehri)) {
            throw new IllegalArgumentException("Kalkış ve varış şehri aynı olamaz.");
        }
        if (temelFiyat.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fiyat sıfırdan küçük olamaz.");
        }

        this.ucusNo = ucusNo;
        this.kalkisSehri = kalkisSehri;
        this.varisSehri = varisSehri;
        this.tarihSaat = tarihSaat;
        this.temelFiyat = temelFiyat;
        this.koltuklar = new ArrayList<>();
        // Şehir adıyla oluşturulan uçuşlar o şehrin ana havalimanına bağlanır (havalimanı yoksa kod boş kalır)
        eksikHavalimaniKodlariniTamamla();
    }

    // Uçuşa koltuk ekleme metodu
    public void koltukEkle(Koltuk koltuk) {
        this.koltuklar.add(koltuk);
    }

    // Uçuşun koltuk listesini döndürür
    public List<Koltuk> getKoltuklar() {
        return koltuklar;
    }

    // Belirli bir numaraya sahip koltuğu bulur
    public Koltuk koltukBul(String koltukNo) {
        for (Koltuk k : koltuklar) {
            if (k.getKoltukNo().equals(koltukNo)) {
                return k;
            }
        }
        return null; // Koltuk bulunamadıysa
    }

    // Boş koltuk sayısını hesaplar
    public int getBosKoltukSayisi() {
        int bos = 0;
        for (Koltuk k : koltuklar) {
            if (k.isMusaitMi()) {
                bos++;
            }
        }
        return bos;
    }

    // Temel Getter Metotları
    public String getUcusNo() { return ucusNo; }
    public String getKalkisSehri() { return kalkisSehri; }
    public String getVarisSehri() { return varisSehri; }
    public String getTarihSaat() { return tarihSaat; }
    public BigDecimal getTemelFiyat() { return temelFiyat; }

    /** Kalkış havalimanının IATA kodu; şehrin havalimanı yoksa null. */
    public String getKalkisKodu() {
        return kalkisKodu != null ? kalkisKodu : varsayilanKod(kalkisSehri);
    }

    /** Varış havalimanının IATA kodu; şehrin havalimanı yoksa null. */
    public String getVarisKodu() {
        return varisKodu != null ? varisKodu : varsayilanKod(varisSehri);
    }

    public Havalimani getKalkisHavalimani() { return HavalimaniVerisi.bul(getKalkisKodu()); }
    public Havalimani getVarisHavalimani() { return HavalimaniVerisi.bul(getVarisKodu()); }

    /**
     * Kodu olmayan (eski) uçuşa şehir adından havalimanı kodu yazar. Kodu zaten olanı değiştirmez.
     * Bir şey değiştiyse true döner; yönetici bu durumda veriyi kaydeder.
     */
    boolean eksikHavalimaniKodlariniTamamla() {
        boolean degisti = false;
        if (kalkisKodu == null && varsayilanKod(kalkisSehri) != null) { kalkisKodu = varsayilanKod(kalkisSehri); degisti = true; }
        if (varisKodu == null && varsayilanKod(varisSehri) != null) { varisKodu = varsayilanKod(varisSehri); degisti = true; }
        return degisti;
    }

    private static String varsayilanKod(String sehir) {
        Havalimani h = HavalimaniVerisi.varsayilan(sehir);
        return h == null ? null : h.getIataKodu();
    }

    // Admin uçuşun saatini ve fiyatını değiştirebilir (kesilmiş biletlerin tutarı değişmez)
    public void guncelle(String yeniTarihSaat, BigDecimal yeniFiyat) {
        this.tarihSaat = yeniTarihSaat;
        this.temelFiyat = yeniFiyat;
    }

    // Listelerde güzel görünmesi için
    @Override
    public String toString() {
        return ucusNo + " | " + kalkisSehri + " -> " + varisSehri + " (" + tarihSaat + ")";
    }
}