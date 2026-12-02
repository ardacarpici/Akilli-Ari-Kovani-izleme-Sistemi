package com.akillikovan.model;

public enum SensorTuru {
    SICAKLIK("Sıcaklık", "°C"),
    NEM("Nem", "%"),
    AGIRLIK("Ağırlık", "kg");

    private final String etiket;
    private final String birim;

    SensorTuru(String etiket, String birim) {
        this.etiket = etiket;
        this.birim = birim;
    }

    public String getEtiket() {
        return etiket;
    }

    public String getBirim() {
        return birim;
    }

    @Override
    public String toString() {
        return etiket;
    }
}
