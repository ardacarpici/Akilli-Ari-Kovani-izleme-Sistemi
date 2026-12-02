package com.akillikovan.model;

import java.util.Random;

public class NemSensoru extends Sensor {

    public static final double VARSAYILAN_DEGER = 58.0;
    private static final double HEDEF_NEM = 58.0;
    private static final double ANI_ARTIS_OLASILIGI = 0.04;

    public NemSensoru(int id, double baslangicDegeri) {
        super(id, baslangicDegeri);
    }

    @Override
    public SensorTuru getTur() {
        return SensorTuru.NEM;
    }

    @Override
    public double getMinGecerli() {
        return 0.0;
    }

    @Override
    public double getMaxGecerli() {
        return 100.0;
    }

    @Override
    protected double simuleEt(double mevcutDeger, Random rastgele) {
        double yeniDeger = mevcutDeger + (HEDEF_NEM - mevcutDeger) * 0.3 + rastgele.nextGaussian() * 1.8;
        if (rastgele.nextDouble() < ANI_ARTIS_OLASILIGI) {
            yeniDeger += 12.0 + rastgele.nextDouble() * 10.0;
        }
        return Math.max(0.0, Math.min(100.0, yeniDeger));
    }
}
