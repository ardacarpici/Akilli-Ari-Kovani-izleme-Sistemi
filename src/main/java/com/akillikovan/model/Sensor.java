package com.akillikovan.model;

import com.akillikovan.istisna.GecersizOlcumException;
import java.util.Random;

public abstract class Sensor {

    public static final double ARIZA_DEGERI = -999.0;
    private static final double KALICI_ARIZA_OLASILIGI = 0.003;
    private static final double ANLIK_ARIZA_OLASILIGI = 0.02;
    private static final int KALICI_ARIZA_SURESI = 3;

    private int id;
    private double sonDeger;
    private double oncekiDeger;
    private boolean arizali;
    private int kalanArizaliOkuma;
    private final Random rastgele = new Random();

    protected Sensor(int id, double baslangicDegeri) {
        this.id = id;
        this.sonDeger = baslangicDegeri;
        this.oncekiDeger = baslangicDegeri;
    }

    public abstract SensorTuru getTur();

    public abstract double getMinGecerli();

    public abstract double getMaxGecerli();

    protected abstract double simuleEt(double mevcutDeger, Random rastgele);

    public double olc() throws GecersizOlcumException {
        double okunan;
        double zar = rastgele.nextDouble();
        if (kalanArizaliOkuma > 0) {
            kalanArizaliOkuma--;
            okunan = ARIZA_DEGERI;
        } else if (zar < KALICI_ARIZA_OLASILIGI) {
            kalanArizaliOkuma = KALICI_ARIZA_SURESI;
            okunan = ARIZA_DEGERI;
        } else if (zar < KALICI_ARIZA_OLASILIGI + ANLIK_ARIZA_OLASILIGI) {
            okunan = ARIZA_DEGERI;
        } else {
            okunan = simuleEt(sonDeger, rastgele);
        }
        degeriKaydet(okunan);
        return sonDeger;
    }

    public void degeriKaydet(double deger) throws GecersizOlcumException {
        dogrula(deger);
        oncekiDeger = sonDeger;
        sonDeger = Math.round(deger * 10.0) / 10.0;
        arizali = false;
    }

    public void dogrula(double deger) throws GecersizOlcumException {
        if (Double.isNaN(deger) || deger < getMinGecerli() || deger > getMaxGecerli()) {
            throw new GecersizOlcumException(getTur(), deger);
        }
    }

    public double getDegisim() {
        return Math.round((sonDeger - oncekiDeger) * 10.0) / 10.0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getSonDeger() {
        return sonDeger;
    }

    public double getOncekiDeger() {
        return oncekiDeger;
    }

    public boolean isArizali() {
        return arizali;
    }

    public void setArizali(boolean arizali) {
        this.arizali = arizali;
    }
}
