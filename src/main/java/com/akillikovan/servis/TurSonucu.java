package com.akillikovan.servis;

import java.time.LocalDateTime;

public class TurSonucu {

    private final LocalDateTime zaman;
    private final int okunanSensor;
    private final int arizaliSensor;
    private final int yeniAlarm;

    public TurSonucu(LocalDateTime zaman, int okunanSensor, int arizaliSensor, int yeniAlarm) {
        this.zaman = zaman;
        this.okunanSensor = okunanSensor;
        this.arizaliSensor = arizaliSensor;
        this.yeniAlarm = yeniAlarm;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public int getOkunanSensor() {
        return okunanSensor;
    }

    public int getArizaliSensor() {
        return arizaliSensor;
    }

    public int getYeniAlarm() {
        return yeniAlarm;
    }
}
