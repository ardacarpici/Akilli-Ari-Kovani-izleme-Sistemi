package com.akillikovan.model;

import java.time.LocalDateTime;

public class Alarm {

    private int id;
    private final int kovanId;
    private String kovanAdi;
    private final AlarmTuru tur;
    private final AlarmSeviyesi seviye;
    private final String mesaj;
    private final LocalDateTime zaman;
    private boolean okundu;

    public Alarm(int id, int kovanId, AlarmTuru tur, AlarmSeviyesi seviye, String mesaj,
                 LocalDateTime zaman, boolean okundu) {
        this.id = id;
        this.kovanId = kovanId;
        this.tur = tur;
        this.seviye = seviye;
        this.mesaj = mesaj;
        this.zaman = zaman;
        this.okundu = okundu;
    }

    public Alarm(int kovanId, AlarmTuru tur, AlarmSeviyesi seviye, String mesaj, LocalDateTime zaman) {
        this(0, kovanId, tur, seviye, mesaj, zaman, false);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKovanId() {
        return kovanId;
    }

    public String getKovanAdi() {
        return kovanAdi;
    }

    public void setKovanAdi(String kovanAdi) {
        this.kovanAdi = kovanAdi;
    }

    public AlarmTuru getTur() {
        return tur;
    }

    public AlarmSeviyesi getSeviye() {
        return seviye;
    }

    public String getMesaj() {
        return mesaj;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }
}
