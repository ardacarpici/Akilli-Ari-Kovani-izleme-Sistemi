package com.akillikovan.istisna;

import com.akillikovan.model.SensorTuru;

public class GecersizOlcumException extends Exception {

    private static final long serialVersionUID = 1L;

    private final SensorTuru sensorTuru;
    private final double okunanDeger;

    public GecersizOlcumException(SensorTuru sensorTuru, double okunanDeger) {
        super(sensorTuru.getEtiket() + " sensöründen geçersiz değer okundu: " + okunanDeger);
        this.sensorTuru = sensorTuru;
        this.okunanDeger = okunanDeger;
    }

    public SensorTuru getSensorTuru() {
        return sensorTuru;
    }

    public double getOkunanDeger() {
        return okunanDeger;
    }
}
