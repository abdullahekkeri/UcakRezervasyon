package com.example.ucakrezervasyon;

import java.util.Locale;

/**
 * Havalimanı (Airport) modeli. Her havalimanı ayrı bir kayıttır ve IATA koduyla tanımlanır;
 * aynı şehirde birden fazla havalimanı olabilir (ör. İstanbul: IST ve SAW).
 * Nesne değişmezdir (immutable): oluşturulduktan sonra alanları değiştirilemez.
 */
public class Havalimani implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String sehir;     // Hizmet verdiği şehir (il), ör. "İstanbul"
    private final String ad;        // Havalimanının adı (kaynak veri setindeki haliyle)
    private final String iataKodu;  // 3 harfli IATA kodu, ör. "SAW" (benzersiz)
    private final String icaoKodu;  // 4 harfli ICAO kodu, ör. "LTFJ" (isteğe bağlı)

    public Havalimani(int id, String sehir, String ad, String iataKodu, String icaoKodu) {
        // Kapsülleme: hatalı kayıt oluşturulmasını engelle
        if (id <= 0) throw new IllegalArgumentException("Havalimanı ID pozitif olmalı.");
        if (sehir == null || sehir.isBlank()) throw new IllegalArgumentException("Şehir boş olamaz.");
        if (ad == null || ad.isBlank()) throw new IllegalArgumentException("Havalimanı adı boş olamaz.");
        if (iataKodu == null || !iataKodu.matches("[A-Z]{3}"))
            throw new IllegalArgumentException("IATA kodu 3 büyük harf olmalı: " + iataKodu);
        if (icaoKodu != null && !icaoKodu.isEmpty() && !icaoKodu.matches("[A-Z]{4}"))
            throw new IllegalArgumentException("ICAO kodu 4 büyük harf olmalı: " + icaoKodu);

        this.id = id;
        this.sehir = sehir;
        this.ad = ad;
        this.iataKodu = iataKodu;
        this.icaoKodu = (icaoKodu == null || icaoKodu.isEmpty()) ? null : icaoKodu;
    }

    public int getId() { return id; }
    public String getSehir() { return sehir; }
    public String getAd() { return ad; }
    public String getIataKodu() { return iataKodu; }
    public String getIcaoKodu() { return icaoKodu; }

    /** Seçim kutularında görünen biçim: "İstanbul – Istanbul Sabiha Gökçen International Airport (SAW)" */
    @Override
    public String toString() {
        return sehir + " – " + ad + " (" + iataKodu + ")";
    }

    // İki havalimanı, IATA kodları aynıysa aynıdır
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Havalimani)) return false;
        return iataKodu.equals(((Havalimani) o).iataKodu);
    }

    @Override
    public int hashCode() {
        return iataKodu.hashCode();
    }

    /** Şehir adı karşılaştırmaları için Türkçe kurallarına göre küçük harf (İ/ı doğru çevrilir). */
    static String normalize(String metin) {
        return metin == null ? "" : metin.trim().toLowerCase(Locale.forLanguageTag("tr"));
    }
}
