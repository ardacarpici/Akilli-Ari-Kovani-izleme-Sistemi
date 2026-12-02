package com.akillikovan.model;

public final class SensorFabrikasi {

    private SensorFabrikasi() {
    }

    public static Sensor olustur(SensorTuru tur, int id, double baslangicDegeri) {
        return switch (tur) {
            case SICAKLIK -> new SicaklikSensoru(id, baslangicDegeri);
            case NEM -> new NemSensoru(id, baslangicDegeri);
            case AGIRLIK -> new AgirlikSensoru(id, baslangicDegeri);
        };
    }

    public static double varsayilanDeger(SensorTuru tur) {
        return switch (tur) {
            case SICAKLIK -> SicaklikSensoru.VARSAYILAN_DEGER;
            case NEM -> NemSensoru.VARSAYILAN_DEGER;
            case AGIRLIK -> AgirlikSensoru.VARSAYILAN_DEGER;
        };
    }
}
