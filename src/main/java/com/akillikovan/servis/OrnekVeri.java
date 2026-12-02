package com.akillikovan.servis;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.GecersizOlcumException;
import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Olcum;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.Yonetici;
import com.akillikovan.veritabani.KullaniciDAO;
import com.akillikovan.veritabani.OlcumDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public final class OrnekVeri {

    private static final int GECMIS_SAAT = 48;

    private OrnekVeri() {
    }

    public static void gerekirseYukle(KullaniciDAO kullaniciDAO, KovanServisi kovanServisi, OlcumDAO olcumDAO) {
        if (kullaniciDAO.sayi() > 0) {
            return;
        }
        Yonetici yonetici = new Yonetici(0, "admin", SifreYardimcisi.hashle("admin123"), "Sistem Yöneticisi");
        Arici ahmet = new Arici(0, "ahmet", SifreYardimcisi.hashle("arici123"), "Ahmet Yılmaz");
        Arici ayse = new Arici(0, "ayse", SifreYardimcisi.hashle("arici123"), "Ayşe Demir");
        kullaniciDAO.ekle(yonetici);
        kullaniciDAO.ekle(ahmet);
        kullaniciDAO.ekle(ayse);

        LocalDateTime baslangic = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).minusHours(GECMIS_SAAT);
        LocalDate kurulum = baslangic.toLocalDate().minusMonths(8);
        LocalDate bugun = baslangic.plusHours(GECMIS_SAAT).toLocalDate();
        List<Kovan> kovanlar = new ArrayList<>();
        try {
            Kovan a1 = kovanServisi.kovanEkle(yonetici,
                    new Kovan("Kovan A-1", "Muğla / Ula", ahmet.getId(), kurulum), 34.0, baslangic);
            Kovan a2 = kovanServisi.kovanEkle(yonetici,
                    new Kovan("Kovan A-2", "Muğla / Ula", ahmet.getId(), kurulum), 46.5, baslangic);
            Kovan b1 = kovanServisi.kovanEkle(yonetici,
                    new Kovan("Kovan B-1", "Rize / Çamlıhemşin", ayse.getId(), kurulum), 17.5, baslangic);
            kovanlar.add(a1);
            kovanlar.add(a2);
            kovanlar.add(b1);
            kovanServisi.bakimEkle(ahmet, a1.getId(), bugun.minusDays(6), 9, true,
                    "Ana arı görüldü, yavru düzeni iyi.");
            kovanServisi.bakimEkle(ayse, b1.getId(), bugun.minusDays(50), 7, true,
                    "Kışlık şurup verildi, uçuş deliği daraltıldı.");
        } catch (GecersizGirisException | YetkisizIslemException | KovanBulunamadiException e) {
            throw new IllegalStateException("Örnek veriler yüklenemedi: " + e.getMessage(), e);
        }
        olcumDAO.topluEkle(gecmisOlustur(kovanlar, baslangic));
    }

    private static List<Olcum> gecmisOlustur(List<Kovan> kovanlar, LocalDateTime baslangic) {
        List<Olcum> olcumler = new ArrayList<>();
        for (int saat = 1; saat <= GECMIS_SAAT; saat++) {
            LocalDateTime zaman = baslangic.plusHours(saat);
            for (Kovan kovan : kovanlar) {
                for (Sensor sensor : kovan.getSensorler()) {
                    try {
                        olcumler.add(new Olcum(sensor.getId(), sensor.olc(), zaman));
                    } catch (GecersizOlcumException e) {
                        sensor.setArizali(true);
                    }
                }
            }
        }
        return olcumler;
    }
}
