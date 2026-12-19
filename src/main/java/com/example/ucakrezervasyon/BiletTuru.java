package com.example.ucakrezervasyon;

import java.math.BigDecimal;

// Soyut Sınıf (Abstraction) - Doğrudan "BiletTuru" nesnesi üretilemez.
public abstract class BiletTuru implements java.io.Serializable {
    private String turAdi;

    public BiletTuru(String turAdi) {
        this.turAdi = turAdi;
    }

    public String getTurAdi() {
        return turAdi;
    }

    // Soyut Metot (Polymorphism için temel)
    // Alt sınıflar bu metodu kendi kurallarına göre doldurmak zorundadır.
    public abstract BigDecimal fiyatHesapla(BigDecimal temelFiyat);

    @Override
    public String toString() {
        return turAdi;
    }
}