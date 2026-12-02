package com.akillikovan.model;

public class Arici extends Kullanici {

    public static final String ROL = "ARICI";

    public Arici(int id, String kullaniciAdi, String sifreHash, String adSoyad) {
        super(id, kullaniciAdi, sifreHash, adSoyad);
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String getRolEtiketi() {
        return "Arıcı";
    }

    @Override
    public boolean kovanYonetebilirMi(Kovan kovan) {
        return kovan != null && kovan.getAriciId() == getId();
    }

    @Override
    public boolean kullaniciYonetebilirMi() {
        return false;
    }
}
