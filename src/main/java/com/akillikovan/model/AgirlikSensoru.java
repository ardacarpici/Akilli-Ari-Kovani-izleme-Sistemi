package com.akillikovan.model;

import java.util.Random;

public class AgirlikSensoru extends Sensor {

    public static final double VARSAYILAN_DEGER = 30.0;
    private static final double OGUL_OLASILIGI = 0.01;
    private static final double NEKTAR_OLASILIGI = 0.025;
    private static final double EN_DUSUK_AGIRLIK = 5.0;

    public AgirlikSensoru(int id, double baslangicDegeri) {
        super(id, baslangicDegeri);
    }

    @Override
    public SensorTuru getTur() {
        return SensorTuru.AGIRLIK;
    }

    @Override
    public double getMinGecerli() {
        return 0.0;
    }

    @Override
    public double getMaxGecerli() {
        return 200.0;
    }

    @Override
    protected double simuleEt(double mevcutDeger, Random rastgele) {
        double degisim = rastgele.nextGaussian() * 0.08;
        double zar = rastgele.nextDouble();
        if (zar < OGUL_OLASILIGI) {
            degisim -= 1.8 + rastgele.nextDouble() * 1.5;
        } else if (zar < OGUL_OLASILIGI + NEKTAR_OLASILIGI) {
            degisim += 0.5 + rastgele.nextDouble() * 0.5;
        }
        return Math.max(EN_DUSUK_AGIRLIK, mevcutDeger + degisim);
    }
}
