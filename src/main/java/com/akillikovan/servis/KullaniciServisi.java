package com.akillikovan.servis;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Kullanici;
import com.akillikovan.veritabani.KullaniciDAO;
import java.util.List;
import java.util.Locale;

public class KullaniciServisi {

    private final KullaniciDAO kullaniciDAO;

    public KullaniciServisi(KullaniciDAO kullaniciDAO) {
        this.kullaniciDAO = kullaniciDAO;
    }

    public Kullanici girisYap(String kullaniciAdi, String sifre) throws GecersizGirisException {
        String temizAd = Dogrulayici.zorunluMetin(kullaniciAdi, "Kullanıcı adı", 20).toLowerCase(Locale.ROOT);
        if (sifre == null || sifre.isEmpty()) {
            throw new GecersizGirisException("Şifre boş bırakılamaz.");
        }
        Kullanici kullanici = kullaniciDAO.kullaniciAdiIleBul(temizAd);
        if (kullanici == null || !kullanici.sifreDogruMu(SifreYardimcisi.hashle(sifre))) {
            throw new GecersizGirisException("Kullanıcı adı veya şifre hatalı.");
        }
        return kullanici;
    }

    public Kullanici ariciEkle(Kullanici islemYapan, String kullaniciAdi, String adSoyad, String sifre)
            throws GecersizGirisException, YetkisizIslemException {
        if (!islemYapan.kullaniciYonetebilirMi()) {
            throw new YetkisizIslemException("Kullanıcı eklemek için yönetici yetkisi gerekir.");
        }
        String temizKullaniciAdi = Dogrulayici.kullaniciAdi(kullaniciAdi);
        String temizAdSoyad = Dogrulayici.zorunluMetin(adSoyad, "Ad soyad", 60);
        String temizSifre = Dogrulayici.sifre(sifre);
        if (kullaniciDAO.kullaniciAdiVarMi(temizKullaniciAdi)) {
            throw new GecersizGirisException("\"" + temizKullaniciAdi + "\" kullanıcı adı zaten kullanılıyor.");
        }
        Arici arici = new Arici(0, temizKullaniciAdi, SifreYardimcisi.hashle(temizSifre), temizAdSoyad);
        kullaniciDAO.ekle(arici);
        return arici;
    }

    public List<Kullanici> tumKullanicilar() {
        return kullaniciDAO.tumu();
    }

    public List<Kullanici> aricilar() {
        return kullaniciDAO.aricilar();
    }
}
