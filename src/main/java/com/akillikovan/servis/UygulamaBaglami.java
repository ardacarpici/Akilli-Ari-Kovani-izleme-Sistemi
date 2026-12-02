package com.akillikovan.servis;

import com.akillikovan.veritabani.AlarmDAO;
import com.akillikovan.veritabani.BakimDAO;
import com.akillikovan.veritabani.KovanDAO;
import com.akillikovan.veritabani.KullaniciDAO;
import com.akillikovan.veritabani.OlcumDAO;
import com.akillikovan.veritabani.Veritabani;

public class UygulamaBaglami {

    private final KullaniciServisi kullaniciServisi;
    private final KovanServisi kovanServisi;
    private final IzlemeServisi izlemeServisi;

    public UygulamaBaglami(String veritabaniDosyasi, boolean ornekVeriYuklensin) {
        Veritabani veritabani = new Veritabani(veritabaniDosyasi);
        veritabani.tablolariOlustur();

        KullaniciDAO kullaniciDAO = new KullaniciDAO(veritabani);
        KovanDAO kovanDAO = new KovanDAO(veritabani);
        OlcumDAO olcumDAO = new OlcumDAO(veritabani);
        AlarmDAO alarmDAO = new AlarmDAO(veritabani);
        BakimDAO bakimDAO = new BakimDAO(veritabani);

        kullaniciServisi = new KullaniciServisi(kullaniciDAO);
        kovanServisi = new KovanServisi(kovanDAO, bakimDAO);
        if (ornekVeriYuklensin) {
            OrnekVeri.gerekirseYukle(kullaniciDAO, kovanServisi, olcumDAO);
        }
        izlemeServisi = new IzlemeServisi(kovanDAO, olcumDAO, alarmDAO, bakimDAO, new KuralMotoru());
    }

    public KullaniciServisi getKullaniciServisi() {
        return kullaniciServisi;
    }

    public KovanServisi getKovanServisi() {
        return kovanServisi;
    }

    public IzlemeServisi getIzlemeServisi() {
        return izlemeServisi;
    }
}
