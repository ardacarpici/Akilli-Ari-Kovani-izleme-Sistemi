package com.akillikovan.model;

public class Yonetici extends Kullanici {

    public static final String ROL = "YONETICI";

    public Yonetici(int id, String kullaniciAdi, String sifreHash, String adSoyad) {
        super(id, kullaniciAdi, sifreHash, adSoyad);
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String getRolEtiketi() {
        return "Yönetici";
    }

    @Override
    public boolean kovanYonetebilirMi(Kovan kovan) {
        return kovan != null;
    }

    @Override
    public boolean kullaniciYonetebilirMi() {
        return true;
    }
}
