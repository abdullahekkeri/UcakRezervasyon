package com.example.ucakrezervasyon;

import java.math.BigDecimal;

public class BusinessBileti extends BiletTuru {

    // Business biletler temel fiyatın 1.8 katıdır
    private static final BigDecimal BUSINESS_KATSAYI = new BigDecimal("1.8");

    public BusinessBileti() {
        super("Business");
    }

    @Override
    public BigDecimal fiyatHesapla(BigDecimal temelFiyat) {
        // Temel fiyatı katsayı ile çarpar
        return temelFiyat.multiply(BUSINESS_KATSAYI);
    }
}