package com.example.ucakrezervasyon;

import java.math.BigDecimal;

// Kalıtım (Inheritance) - BiletTuru'nun özelliklerini devralır
public class EkonomiBileti extends BiletTuru {

    public EkonomiBileti() {
        super("Ekonomi"); // Üst sınıfın constructor'ına "Ekonomi" adını yollar
    }

    // Çok Biçimlilik (Polymorphism)
    @Override
    public BigDecimal fiyatHesapla(BigDecimal temelFiyat) {
        // Ekonomi sınıfı temel fiyatın aynısını öder
        return temelFiyat;
    }
}