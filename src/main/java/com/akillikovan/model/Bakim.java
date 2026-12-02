package com.akillikovan.model;

import java.time.LocalDate;

public class Bakim {

    private int id;
    private final int kovanId;
    private final int kullaniciId;
    private String kullaniciAdSoyad;
    private final LocalDate tarih;
    private final int cerceveSayisi;
    private final boolean anaAriGoruldu;
    private final String aciklama;

    public Bakim(int id, int kovanId, int kullaniciId, LocalDate tarih, int cerceveSayisi,
                 boolean anaAriGoruldu, String aciklama) {
        this.id = id;
        this.kovanId = kovanId;
        this.kullaniciId = kullaniciId;
        this.tarih = tarih;
        this.cerceveSayisi = cerceveSayisi;
        this.anaAriGoruldu = anaAriGoruldu;
        this.aciklama = aciklama;
    }

    public Bakim(int kovanId, int kullaniciId, LocalDate tarih, int cerceveSayisi,
                 boolean anaAriGoruldu, String aciklama) {
        this(0, kovanId, kullaniciId, tarih, cerceveSayisi, anaAriGoruldu, aciklama);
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

    public int getKullaniciId() {
        return kullaniciId;
    }

    public String getKullaniciAdSoyad() {
        return kullaniciAdSoyad;
    }

    public void setKullaniciAdSoyad(String kullaniciAdSoyad) {
        this.kullaniciAdSoyad = kullaniciAdSoyad;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public int getCerceveSayisi() {
        return cerceveSayisi;
    }

    public boolean isAnaAriGoruldu() {
        return anaAriGoruldu;
    }

    public String getAciklama() {
        return aciklama;
    }
}
