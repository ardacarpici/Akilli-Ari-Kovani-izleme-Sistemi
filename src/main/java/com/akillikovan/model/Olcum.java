package com.akillikovan.model;

import java.time.LocalDateTime;

public class Olcum {

    private int id;
    private final int sensorId;
    private final double deger;
    private final LocalDateTime zaman;

    public Olcum(int id, int sensorId, double deger, LocalDateTime zaman) {
        this.id = id;
        this.sensorId = sensorId;
        this.deger = deger;
        this.zaman = zaman;
    }

    public Olcum(int sensorId, double deger, LocalDateTime zaman) {
        this(0, sensorId, deger, zaman);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSensorId() {
        return sensorId;
    }

    public double getDeger() {
        return deger;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }
}
