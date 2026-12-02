package com.akillikovan.model;

public abstract class Kullanici {

    private int id;
    private final String kullaniciAdi;
    private final String sifreHash;
    private final String adSoyad;

    protected Kullanici(int id, String kullaniciAdi, String sifreHash, String adSoyad) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifreHash = sifreHash;
        this.adSoyad = adSoyad;
    }

    public abstract String getRol();

    public abstract String getRolEtiketi();

    public abstract boolean kovanYonetebilirMi(Kovan kovan);

    public abstract boolean kullaniciYonetebilirMi();

    public boolean sifreDogruMu(String girilenSifreHash) {
        return sifreHash.equals(girilenSifreHash);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    @Override
    public String toString() {
        return adSoyad;
    }
}
