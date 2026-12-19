package com.example.ucakrezervasyon;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Türkiye'de tarifeli yolcu seferi olan 51 havalimanının salt okunur listesi.
 *
 * Kaynak: https://databrighten.com/reference/airport-codes/turkey/
 * (OurAirports verisi, 19 Kasım 2026 güncellemesi; "51 airports with scheduled service").
 * Havalimanı adları, IATA ve ICAO kodları kaynaktaki haliyle alınmıştır.
 * Şehir alanı, havalimanının bulunduğu ildir (Türkçe yazımıyla); ID'ler kaynaktaki sıradır (IATA'ya göre).
 * Kapanmış havalimanları ve tarifeli seferi olmayanlar listede yoktur.
 */
public final class HavalimaniVerisi {

    private HavalimaniVerisi() { }

    private static final List<Havalimani> LISTE = List.of(
            new Havalimani(1, "İzmir", "Adnan Menderes International Airport", "ADB", "LTBJ"),
            new Havalimani(2, "Adıyaman", "Adıyaman Airport", "ADF", "LTCP"),
            new Havalimani(3, "Ağrı", "Ağrı Airport", "AJI", "LTCO"),
            new Havalimani(4, "Eskişehir", "Hasan Polatkan Airport", "AOE", "LTBY"),
            new Havalimani(5, "Kayseri", "Kayseri Erkilet International Airport", "ASR", "LTAU"),
            new Havalimani(6, "Antalya", "Antalya International Airport", "AYT", "LTAI"),
            new Havalimani(7, "Batman", "Batman Airport", "BAL", "LTCJ"),
            new Havalimani(8, "Bingöl", "Bingöl Airport", "BGG", "LTCU"),
            new Havalimani(9, "Muğla", "Milas Bodrum International Airport", "BJV", "LTFE"),
            new Havalimani(10, "Balıkesir", "Balıkesir Airport", "BZI", "LTBF"),
            new Havalimani(11, "Çanakkale", "Çanakkale Airport", "CKZ", "LTBH"),
            new Havalimani(12, "Adana / Mersin", "Çukurova International Airport", "COV", "LTDB"),
            new Havalimani(13, "Diyarbakır", "Diyarbakır Airport", "DIY", "LTCC"),
            new Havalimani(14, "Muğla", "Dalaman International Airport", "DLM", "LTBS"),
            new Havalimani(15, "Denizli", "Çardak Airport", "DNZ", "LTAY"),
            new Havalimani(16, "Balıkesir", "Balıkesir Koca Seyit Airport", "EDO", "LTFD"),
            new Havalimani(17, "Erzincan", "Erzincan Airport", "ERC", "LTCD"),
            new Havalimani(18, "Erzurum", "Erzurum International Airport", "ERZ", "LTCE"),
            new Havalimani(19, "Ankara", "Esenboğa International Airport", "ESB", "LTAC"),
            new Havalimani(20, "Elazığ", "Elazığ Airport", "EZS", "LTCA"),
            new Havalimani(21, "Şanlıurfa", "Şanlıurfa GAP Airport", "GNY", "LTCS"),
            new Havalimani(22, "Antalya", "Gazipaşa-Alanya Airport", "GZP", "LTFG"),
            new Havalimani(23, "Gaziantep", "Gaziantep Oğuzeli International Airport", "GZT", "LTAJ"),
            new Havalimani(24, "Hatay", "Hatay Airport", "HTY", "LTDA"),
            new Havalimani(25, "Iğdır", "Iğdır Airport", "IGD", "LTCT"),
            new Havalimani(26, "Isparta", "Süleyman Demirel International Airport", "ISE", "LTFC"),
            new Havalimani(27, "İstanbul", "İstanbul Airport", "IST", "LTFM"),
            new Havalimani(28, "Kahramanmaraş", "Kahramanmaraş Airport", "KCM", "LTCN"),
            new Havalimani(29, "Kastamonu", "Kastamonu Airport", "KFS", "LTAL"),
            new Havalimani(30, "Kars", "Kars Airport", "KSY", "LTCF"),
            new Havalimani(31, "Konya", "Konya Airport", "KYA", "LTAN"),
            new Havalimani(32, "Kütahya", "Zafer Airport", "KZR", "LTBZ"),
            new Havalimani(33, "Malatya", "Malatya Erhaç Airport", "MLX", "LTAT"),
            new Havalimani(34, "Mardin", "Mardin Airport", "MQM", "LTCR"),
            new Havalimani(35, "Muş", "Muş Airport", "MSR", "LTCK"),
            new Havalimani(36, "Amasya", "Amasya Merzifon Airport", "MZH", "LTAP"),
            new Havalimani(37, "Nevşehir", "Nevşehir Kapadokya Airport", "NAV", "LTAZ"),
            new Havalimani(38, "Şırnak", "Şırnak Şerafettin Elçi Airport", "NKT", "LTCV"),
            new Havalimani(39, "Sinop", "Sinop Airport", "NOP", "LTCM"),
            new Havalimani(40, "Ordu", "Ordu–Giresun Airport", "OGU", "LTCB"),
            new Havalimani(41, "Zonguldak", "Zonguldak Çaycuma Airport", "ONQ", "LTAS"),
            new Havalimani(42, "Rize", "Rize–Artvin Airport", "RZV", "LTFO"),
            new Havalimani(43, "İstanbul", "Istanbul Sabiha Gökçen International Airport", "SAW", "LTFJ"),
            new Havalimani(44, "Samsun", "Samsun-Çarşamba Airport", "SZF", "LTFH"),
            new Havalimani(45, "Tekirdağ", "Tekirdağ Çorlu Airport", "TEQ", "LTBU"),
            new Havalimani(46, "Tokat", "Tokat Airport", "TJK", "LTAW"),
            new Havalimani(47, "Trabzon", "Trabzon International Airport", "TZX", "LTCG"),
            new Havalimani(48, "Van", "Van Ferit Melen Airport", "VAN", "LTCI"),
            new Havalimani(49, "Sivas", "Sivas Nuri Demirağ Airport", "VAS", "LTAR"),
            new Havalimani(50, "Bursa", "Bursa Yenişehir Airport", "YEI", "LTBR"),
            new Havalimani(51, "Hakkari", "Hakkari Yüksekova Airport", "YKO", "LTCW")
    );

    /** Kodlar uygulama açılırken kontrol edilir: aynı IATA, ICAO veya ID iki kez geçemez. */
    private static final Map<String, Havalimani> IATA_ILE = new HashMap<>();
    static {
        Set<Integer> idler = new HashSet<>();
        Set<String> icaolar = new HashSet<>();
        for (Havalimani h : LISTE) {
            if (IATA_ILE.put(h.getIataKodu(), h) != null)
                throw new IllegalStateException("Tekrarlanan IATA kodu: " + h.getIataKodu());
            if (!idler.add(h.getId()))
                throw new IllegalStateException("Tekrarlanan havalimanı ID: " + h.getId());
            if (h.getIcaoKodu() != null && !icaolar.add(h.getIcaoKodu()))
                throw new IllegalStateException("Tekrarlanan ICAO kodu: " + h.getIcaoKodu());
        }
    }

    /** Seçim kutuları için: şehre, sonra havalimanı adına göre (Türkçe alfabe) sıralı, değiştirilemez liste. */
    private static final List<Havalimani> SIRALI;
    static {
        Collator tr = Collator.getInstance(Locale.forLanguageTag("tr"));
        List<Havalimani> kopya = new ArrayList<>(LISTE);
        kopya.sort(Comparator.comparing(Havalimani::getSehir, tr).thenComparing(Havalimani::getAd, tr));
        SIRALI = Collections.unmodifiableList(kopya);
    }

    /**
     * Havalimanı kodları eklenmeden önce kaydedilmiş uçuşlar sadece şehir adı taşır.
     * Bu tablo, öyle bir şehir adının hangi havalimanına bağlanacağını söyler.
     * Birden fazla havalimanı olan iller ana havalimanına bağlanır; havalimanı olmayan şehirler (Siirt, Uşak, Kocaeli) yoktur.
     */
    private static final Map<String, String> ESKI_SEHIR_VARSAYILAN = Map.of(
            "istanbul", "IST",
            "antalya", "AYT",
            "muğla", "BJV",
            "balıkesir", "BZI",
            "adana", "COV", "mersin", "COV",
            "artvin", "RZV",
            "giresun", "OGU"
    );

    /** Tüm havalimanları, şehir ve ad sırasıyla. */
    public static List<Havalimani> tumu() {
        return SIRALI;
    }

    /** IATA koduna göre havalimanı (büyük/küçük harf fark etmez); bulunamazsa null. */
    public static Havalimani bul(String iataKodu) {
        if (iataKodu == null) return null;
        return IATA_ILE.get(iataKodu.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * Sadece eski kayıtlar için: şehir adından o şehrin (ana) havalimanını bulur; yoksa null.
     * Yeni uçuşlar her zaman doğrudan havalimanı ile oluşturulur.
     */
    static Havalimani varsayilan(String sehir) {
        String aranan = Havalimani.normalize(sehir);
        if (aranan.isEmpty()) return null;
        String kod = ESKI_SEHIR_VARSAYILAN.get(aranan);
        if (kod != null) return bul(kod);
        Havalimani bulunan = null;
        for (Havalimani h : LISTE) {
            if (Havalimani.normalize(h.getSehir()).equals(aranan)) {
                if (bulunan != null) return null; // birden fazla varsa ve tabloda yoksa tahmin etme
                bulunan = h;
            }
        }
        return bulunan;
    }
}
