package com.akillikovan.servis;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Bakim;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Kullanici;
import com.akillikovan.model.SensorFabrikasi;
import com.akillikovan.model.SensorTuru;
import com.akillikovan.veritabani.BakimDAO;
import com.akillikovan.veritabani.KovanDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class KovanServisi {

    public static final double MIN_AGIRLIK = 5.0;
    public static final double MAX_AGIRLIK = 150.0;
    public static final int MAX_CERCEVE = 40;
    public static final int AD_UZUNLUGU = 40;
    public static final int KONUM_UZUNLUGU = 60;
    public static final int ACIKLAMA_UZUNLUGU = 500;

    private final KovanDAO kovanDAO;
    private final BakimDAO bakimDAO;

    public KovanServisi(KovanDAO kovanDAO, BakimDAO bakimDAO) {
        this.kovanDAO = kovanDAO;
        this.bakimDAO = bakimDAO;
    }

    public List<Kovan> gorunurKovanlar(Kullanici kullanici) {
        List<Kovan> sonuc = new ArrayList<>();
        for (Kovan kovan : kovanDAO.tumu()) {
            if (kullanici.kovanYonetebilirMi(kovan)) {
                sonuc.add(kovan);
            }
        }
        return sonuc;
    }

    public Kovan kovanEkle(Kullanici islemYapan, Kovan kovan, double baslangicAgirligi, LocalDateTime olcumZamani)
            throws GecersizGirisException, YetkisizIslemException {
        bilgileriDogrula(kovan);
        if (kovan.getKurulumTarihi() == null || kovan.getKurulumTarihi().isAfter(olcumZamani.toLocalDate())) {
            throw new GecersizGirisException("Kurulum tarihi ileri bir tarih olamaz.");
        }
        if (baslangicAgirligi < MIN_AGIRLIK || baslangicAgirligi > MAX_AGIRLIK) {
            throw new GecersizGirisException("Başlangıç ağırlığı " + (int) MIN_AGIRLIK + " ile "
                    + (int) MAX_AGIRLIK + " kg arasında olmalıdır.");
        }
        yetkiKontrol(islemYapan, kovan);
        adBenzersizMi(kovan);

        for (SensorTuru tur : SensorTuru.values()) {
            double baslangicDegeri = (tur == SensorTuru.AGIRLIK) ? baslangicAgirligi : SensorFabrikasi.varsayilanDeger(tur);
            kovan.sensorEkle(SensorFabrikasi.olustur(tur, 0, baslangicDegeri));
        }
        kovanDAO.ekle(kovan, olcumZamani);
        return kovan;
    }

    public void kovanGuncelle(Kullanici islemYapan, Kovan guncelKovan)
            throws GecersizGirisException, YetkisizIslemException, KovanBulunamadiException {
        Kovan mevcutKovan = kovanDAO.idIleBul(guncelKovan.getId());
        yetkiKontrol(islemYapan, mevcutKovan);
        bilgileriDogrula(guncelKovan);
        yetkiKontrol(islemYapan, guncelKovan);
        adBenzersizMi(guncelKovan);
        kovanDAO.guncelle(guncelKovan);
    }

    public void kovanSil(Kullanici islemYapan, int kovanId) throws KovanBulunamadiException, YetkisizIslemException {
        Kovan kovan = kovanDAO.idIleBul(kovanId);
        yetkiKontrol(islemYapan, kovan);
        kovanDAO.sil(kovanId);
    }

    public Bakim bakimEkle(Kullanici islemYapan, int kovanId, LocalDate tarih, int cerceveSayisi,
                           boolean anaAriGoruldu, String aciklama)
            throws GecersizGirisException, YetkisizIslemException, KovanBulunamadiException {
        Kovan kovan = kovanDAO.idIleBul(kovanId);
        yetkiKontrol(islemYapan, kovan);
        if (tarih == null) {
            throw new GecersizGirisException("Bakım tarihi boş bırakılamaz.");
        }
        if (tarih.isBefore(kovan.getKurulumTarihi())) {
            throw new GecersizGirisException("Bakım tarihi, kovanın kurulum tarihinden ("
                    + kovan.getKurulumTarihi().format(Dogrulayici.TARIH_BICIMI) + ") önce olamaz.");
        }
        if (cerceveSayisi < 0 || cerceveSayisi > MAX_CERCEVE) {
            throw new GecersizGirisException("Çerçeve sayısı 0 ile " + MAX_CERCEVE + " arasında olmalıdır.");
        }
        String temizAciklama = (aciklama == null) ? "" : aciklama.trim();
        if (temizAciklama.length() > ACIKLAMA_UZUNLUGU) {
            throw new GecersizGirisException("Açıklama en fazla " + ACIKLAMA_UZUNLUGU + " karakter olabilir.");
        }
        Bakim bakim = new Bakim(kovanId, islemYapan.getId(), tarih, cerceveSayisi, anaAriGoruldu, temizAciklama);
        bakimDAO.ekle(bakim);
        return bakim;
    }

    public List<Bakim> bakimlar(int kovanId) {
        return bakimDAO.kovaninBakimlari(kovanId);
    }

    private void bilgileriDogrula(Kovan kovan) throws GecersizGirisException {
        kovan.setAd(Dogrulayici.zorunluMetin(kovan.getAd(), "Kovan adı", AD_UZUNLUGU));
        kovan.setKonum(Dogrulayici.zorunluMetin(kovan.getKonum(), "Konum", KONUM_UZUNLUGU));
        if (kovan.getAriciId() <= 0) {
            throw new GecersizGirisException("Kovan için bir arıcı seçilmelidir.");
        }
    }

    private void adBenzersizMi(Kovan kovan) throws GecersizGirisException {
        if (kovanDAO.adKullaniliyorMu(kovan.getAriciId(), kovan.getAd(), kovan.getId())) {
            throw new GecersizGirisException("Bu arıcının \"" + kovan.getAd() + "\" adında başka bir kovanı var.");
        }
    }

    private void yetkiKontrol(Kullanici kullanici, Kovan kovan) throws YetkisizIslemException {
        if (!kullanici.kovanYonetebilirMi(kovan)) {
            throw new YetkisizIslemException("Bu kovan üzerinde işlem yapma yetkiniz yok.");
        }
    }
}
