package com.akillikovan.servis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.akillikovan.TestVeritabani;
import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.AlarmTuru;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.KovanDurumu;
import com.akillikovan.model.Mevsim;
import com.akillikovan.model.Yonetici;
import com.akillikovan.veritabani.AlarmDAO;
import com.akillikovan.veritabani.BakimDAO;
import com.akillikovan.veritabani.KovanDAO;
import com.akillikovan.veritabani.KullaniciDAO;
import com.akillikovan.veritabani.OlcumDAO;
import com.akillikovan.veritabani.Veritabani;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IzlemeServisiTest {

    private static final LocalDateTime ZAMAN = LocalDateTime.of(2026, 12, 3, 10, 0);

    private TestVeritabani testVeritabani;
    private KovanDAO kovanDAO;
    private OlcumDAO olcumDAO;
    private AlarmDAO alarmDAO;
    private BakimDAO bakimDAO;
    private Arici ahmet;
    private Kovan ahmetinKovani;
    private Kovan ayseninKovani;

    @BeforeEach
    void hazirla() throws Exception {
        testVeritabani = new TestVeritabani();
        Veritabani veritabani = testVeritabani.getVeritabani();
        KullaniciDAO kullaniciDAO = new KullaniciDAO(veritabani);
        Yonetici yonetici = new Yonetici(0, "admin", SifreYardimcisi.hashle("admin123"), "Yönetici");
        ahmet = new Arici(0, "ahmet", SifreYardimcisi.hashle("arici123"), "Ahmet Yılmaz");
        Arici ayse = new Arici(0, "ayse", SifreYardimcisi.hashle("arici123"), "Ayşe Demir");
        kullaniciDAO.ekle(yonetici);
        kullaniciDAO.ekle(ahmet);
        kullaniciDAO.ekle(ayse);

        kovanDAO = new KovanDAO(veritabani);
        olcumDAO = new OlcumDAO(veritabani);
        alarmDAO = new AlarmDAO(veritabani);
        bakimDAO = new BakimDAO(veritabani);
        KovanServisi kovanServisi = new KovanServisi(kovanDAO, bakimDAO);
        LocalDate kurulum = LocalDate.of(2026, 5, 1);
        ahmetinKovani = kovanServisi.kovanEkle(yonetici, new Kovan("A-1", "Muğla", ahmet.getId(), kurulum), 30, ZAMAN);
        ayseninKovani = kovanServisi.kovanEkle(yonetici, new Kovan("B-1", "Rize", ayse.getId(), kurulum), 30, ZAMAN);
    }

    @AfterEach
    void temizle() throws IOException {
        testVeritabani.sil();
    }

    private IzlemeServisi servis(KuralMotoru motor) {
        return new IzlemeServisi(kovanDAO, olcumDAO, alarmDAO, bakimDAO, motor);
    }

    private KuralMotoru herZamanAlarmVeren(AlarmTuru tur, AlarmSeviyesi seviye) {
        return new KuralMotoru() {
            @Override
            public List<Alarm> degerlendir(Kovan kovan, Mevsim mevsim, LocalDateTime zaman, LocalDate sonBakim) {
                return List.of(new Alarm(kovan.getId(), tur, seviye, "Test alarmı", zaman));
            }
        };
    }

    @Test
    @DisplayName("Her tur simülasyon saatini bir saat ilerletir ve tüm sensörleri okur")
    void birSaatIlerler() {
        IzlemeServisi servis = servis(new KuralMotoru());
        assertEquals(ZAMAN, servis.getSimulasyonZamani());
        int onceki = olcumDAO.sayi();
        TurSonucu sonuc = servis.birSaatIlerle();
        assertEquals(ZAMAN.plusHours(1), sonuc.getZaman());
        assertEquals(6, sonuc.getOkunanSensor() + sonuc.getArizaliSensor());
        assertEquals(onceki + sonuc.getOkunanSensor(), olcumDAO.sayi());
    }

    @Test
    @DisplayName("Aynı türde okunmamış alarm varken yenisi üretilmez")
    void ayniAlarmTekrarlanmaz() throws Exception {
        IzlemeServisi servis = servis(herZamanAlarmVeren(AlarmTuru.ASIRI_ISINMA, AlarmSeviyesi.KRITIK));
        servis.birSaatIlerle();
        servis.birSaatIlerle();
        servis.birSaatIlerle();
        assertEquals(2, alarmDAO.listele(true, 100).size());
        assertEquals(KovanDurumu.KRITIK, kovanDAO.idIleBul(ahmetinKovani.getId()).getDurum());
    }

    @Test
    @DisplayName("Alarm okununca kovan durumu normale döner")
    void okunanAlarmDurumuDuzeltir() throws Exception {
        IzlemeServisi servis = servis(herZamanAlarmVeren(AlarmTuru.YUKSEK_NEM, AlarmSeviyesi.UYARI));
        servis.birSaatIlerle();
        assertEquals(KovanDurumu.UYARI, kovanDAO.idIleBul(ahmetinKovani.getId()).getDurum());
        for (Alarm alarm : alarmDAO.acikAlarmlar(ahmetinKovani.getId())) {
            servis.alarmOkunduIsaretle(alarm);
        }
        assertEquals(KovanDurumu.NORMAL, kovanDAO.idIleBul(ahmetinKovani.getId()).getDurum());
        assertEquals(KovanDurumu.UYARI, kovanDAO.idIleBul(ayseninKovani.getId()).getDurum());
    }

    @Test
    @DisplayName("Bakım girilince açık bakım alarmı otomatik kapanır")
    void bakimAlarmiKapanir() throws Exception {
        IzlemeServisi servis = servis(herZamanAlarmVeren(AlarmTuru.BAKIM_ZAMANI, AlarmSeviyesi.UYARI));
        servis.birSaatIlerle();
        servis.bakimYapildi(ahmetinKovani.getId());
        assertFalse(alarmDAO.acikAlarmVarMi(ahmetinKovani.getId(), AlarmTuru.BAKIM_ZAMANI));
        assertEquals(KovanDurumu.NORMAL, kovanDAO.idIleBul(ahmetinKovani.getId()).getDurum());
    }

    @Test
    @DisplayName("Seçilen mevsim takvimdeki mevsimin önüne geçer")
    void secilenMevsim() {
        IzlemeServisi servis = servis(new KuralMotoru());
        assertEquals(Mevsim.KIS, servis.getAktifMevsim());
        servis.setSecilenMevsim(Mevsim.YAZ);
        assertEquals(Mevsim.YAZ, servis.getAktifMevsim());
        servis.setSecilenMevsim(null);
        assertEquals(Mevsim.KIS, servis.getAktifMevsim());
    }

    @Test
    @DisplayName("Arıcı yalnızca kendi kovanlarının alarmlarını görür")
    void alarmlarSuzulur() {
        IzlemeServisi servis = servis(herZamanAlarmVeren(AlarmTuru.YUKSEK_NEM, AlarmSeviyesi.UYARI));
        servis.birSaatIlerle();
        List<Alarm> gorunen = servis.gorunurAlarmlar(List.of(ahmetinKovani), true);
        assertEquals(1, gorunen.size());
        assertEquals("A-1", gorunen.get(0).getKovanAdi());
    }
}
