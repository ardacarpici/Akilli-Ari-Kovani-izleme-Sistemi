package com.akillikovan.model;

import java.util.Random;

public class SicaklikSensoru extends Sensor {

    public static final double VARSAYILAN_DEGER = 34.5;
    private static final double HEDEF_SICAKLIK = 34.5;
    private static final double ANI_ARTIS_OLASILIGI = 0.04;

    public SicaklikSensoru(int id, double baslangicDegeri) {
        super(id, baslangicDegeri);
    }

    @Override
    public SensorTuru getTur() {
        return SensorTuru.SICAKLIK;
    }

    @Override
    public double getMinGecerli() {
        return -40.0;
    }

    @Override
    public double getMaxGecerli() {
        return 70.0;
    }

    @Override
    protected double simuleEt(double mevcutDeger, Random rastgele) {
        double yeniDeger = mevcutDeger + (HEDEF_SICAKLIK - mevcutDeger) * 0.35 + rastgele.nextGaussian() * 0.4;
        if (rastgele.nextDouble() < ANI_ARTIS_OLASILIGI) {
            yeniDeger += 2.0 + rastgele.nextDouble() * 2.5;
        }
        return yeniDeger;
    }
}
