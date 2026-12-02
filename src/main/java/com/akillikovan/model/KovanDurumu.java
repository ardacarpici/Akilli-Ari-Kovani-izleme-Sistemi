package com.akillikovan.model;

public enum KovanDurumu {
    NORMAL("Normal"),
    UYARI("Uyarı"),
    KRITIK("Kritik");

    private final String etiket;

    KovanDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
