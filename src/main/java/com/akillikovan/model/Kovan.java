package com.akillikovan.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kovan {

    private int id;
    private String ad;
    private String konum;
    private int ariciId;
    private String ariciAdi;
    private final LocalDate kurulumTarihi;
    private KovanDurumu durum;
    private final List<Sensor> sensorler = new ArrayList<>();

    public Kovan(int id, String ad, String konum, int ariciId, LocalDate kurulumTarihi, KovanDurumu durum) {
        this.id = id;
        this.ad = ad;
        this.konum = konum;
        this.ariciId = ariciId;
        this.kurulumTarihi = kurulumTarihi;
        this.durum = durum;
    }

    public Kovan(String ad, String konum, int ariciId, LocalDate kurulumTarihi) {
        this(0, ad, konum, ariciId, kurulumTarihi, KovanDurumu.NORMAL);
    }

    public void sensorEkle(Sensor sensor) {
        if (sensorBul(sensor.getTur()) != null) {
            throw new IllegalStateException(ad + " kovanında zaten " + sensor.getTur().getEtiket() + " sensörü var.");
        }
        sensorler.add(sensor);
    }

    public Sensor sensorBul(SensorTuru tur) {
        for (Sensor sensor : sensorler) {
            if (sensor.getTur() == tur) {
                return sensor;
            }
        }
        return null;
    }

    public List<Sensor> getSensorler() {
        return Collections.unmodifiableList(sensorler);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getKonum() {
        return konum;
    }

    public void setKonum(String konum) {
        this.konum = konum;
    }

    public int getAriciId() {
        return ariciId;
    }

    public void setAriciId(int ariciId) {
        this.ariciId = ariciId;
    }

    public String getAriciAdi() {
        return ariciAdi;
    }

    public void setAriciAdi(String ariciAdi) {
        this.ariciAdi = ariciAdi;
    }

    public LocalDate getKurulumTarihi() {
        return kurulumTarihi;
    }

    public KovanDurumu getDurum() {
        return durum;
    }

    public void setDurum(KovanDurumu durum) {
        this.durum = durum;
    }

    @Override
    public String toString() {
        return ad;
    }
}
