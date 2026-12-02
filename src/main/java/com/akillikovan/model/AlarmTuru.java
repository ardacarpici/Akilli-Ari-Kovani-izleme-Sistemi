package com.akillikovan.model;

public enum AlarmTuru {
    ASIRI_ISINMA("Aşırı ısınma"),
    DUSUK_SICAKLIK("Düşük sıcaklık"),
    YUKSEK_NEM("Yüksek nem"),
    OGUL_SUPHESI("Oğul / hırsızlık şüphesi"),
    NEKTAR_AKISI("Nektar akışı"),
    HASAT_ZAMANI("Hasat zamanı"),
    BESLEME_GEREKLI("Besleme gerekli"),
    BAKIM_ZAMANI("Bakım zamanı"),
    SENSOR_ARIZASI("Sensör arızası");

    private final String etiket;

    AlarmTuru(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
