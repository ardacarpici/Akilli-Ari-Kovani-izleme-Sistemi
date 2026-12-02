package com.akillikovan.model;

public enum AlarmSeviyesi {
    BILGI("Bilgi"),
    UYARI("Uyarı"),
    KRITIK("Kritik");

    private final String etiket;

    AlarmSeviyesi(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
