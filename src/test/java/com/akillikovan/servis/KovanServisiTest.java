package com.akillikovan.servis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.akillikovan.TestVeritabani;
import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Bakim;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.SensorTuru;
import com.akillikovan.model.Yonetici;
import com.akillikovan.veritabani.BakimDAO;
import com.akillikovan.veritabani.KovanDAO;
import com.akillikovan.veritabani.KullaniciDAO;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KovanServisiTest {

    private static final LocalDateTime ZAMAN = LocalDateTime.of(2026, 12, 3, 10, 0);
    private static final LocalDate KURULUM = LocalDate.of(2026, 5, 1);

    private TestVeritabani testVeritabani;
    private KovanDAO kovanDAO;
    private KovanServisi servis;
    private Yonetici yonetici;
    private Arici ahmet;
    private Arici ayse;

    @BeforeEach
    void hazirla() throws IOException {
        testVeritabani = new TestVeritabani();
        KullaniciDAO kullaniciDAO = new KullaniciDAO(testVeritabani.getVeritabani());
        yonetici = new Yonetici(0, "admin", SifreYardimcisi.hashle("admin123"), "Sistem Yöneticisi");
        ahmet = new Arici(0, "ahmet", SifreYardimcisi.hashle("arici123"), "Ahmet Yılmaz");
        ayse = new Arici(0, "ayse", SifreYardimcisi.hashle("arici123"), "Ayşe Demir");
        kullaniciDAO.ekle(yonetici);
        kullaniciDAO.ekle(ahmet);
        kullaniciDAO.ekle(ayse);
        kovanDAO = new KovanDAO(testVeritabani.getVeritabani());
        servis = new KovanServisi(kovanDAO, new BakimDAO(testVeritabani.getVeritabani()));
    }

    @AfterEach
    void temizle() throws IOException {
        testVeritabani.sil();
    }

    private Kovan yeniKovan(String ad, int ariciId) {
        return new Kovan(ad, "Muğla / Ula", ariciId, KURULUM);
    }

    @Test
    @DisplayName("Yeni kovan üç sensörüyle ve başlangıç ağırlığıyla kaydedilir")
    void kovanSensorleriyleKaydedilir() throws Exception {
        Kovan kovan = servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 32.5, ZAMAN);
        Kovan okunan = kovanDAO.idIleBul(kovan.getId());
        assertEquals(3, okunan.getSensorler().size());
        assertEquals(32.5, okunan.sensorBul(SensorTuru.AGIRLIK).getSonDeger(), 0.0001);
        assertEquals("Ahmet Yılmaz", okunan.getAriciAdi());
    }

    @Test
    @DisplayName("Boş kovan adı ve sınır dışı ağırlık reddedilir, veritabanına kayıt düşmez")
    void hataliBilgilerReddedilir() {
        assertThrows(GecersizGirisException.class,
                () -> servis.kovanEkle(ahmet, yeniKovan("   ", ahmet.getId()), 30, ZAMAN));
        assertThrows(GecersizGirisException.class,
                () -> servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 2.0, ZAMAN));
        assertTrue(kovanDAO.tumu().isEmpty());
    }

    @Test
    @DisplayName("İleri tarihli kurulum reddedilir")
    void ileriTarihliKurulumReddedilir() {
        Kovan kovan = new Kovan("A-1", "Muğla", ahmet.getId(), ZAMAN.toLocalDate().plusDays(7));
        assertThrows(GecersizGirisException.class, () -> servis.kovanEkle(ahmet, kovan, 30, ZAMAN));
    }

    @Test
    @DisplayName("Aynı arıcının aynı adla ikinci kovanı olamaz, farklı arıcılar aynı adı kullanabilir")
    void kovanAdiBenzersizligi() throws Exception {
        servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 30, ZAMAN);
        assertThrows(GecersizGirisException.class,
                () -> servis.kovanEkle(ahmet, yeniKovan("a-1", ahmet.getId()), 30, ZAMAN));
        servis.kovanEkle(ayse, yeniKovan("A-1", ayse.getId()), 30, ZAMAN);
        assertEquals(2, kovanDAO.tumu().size());
    }

    @Test
    @DisplayName("Arıcı başkası adına kovan ekleyemez, başkasının kovanını silemez")
    void yetkiKontrolu() throws Exception {
        assertThrows(YetkisizIslemException.class,
                () -> servis.kovanEkle(ahmet, yeniKovan("X-1", ayse.getId()), 30, ZAMAN));
        Kovan ayseninKovani = servis.kovanEkle(ayse, yeniKovan("B-1", ayse.getId()), 30, ZAMAN);
        assertThrows(YetkisizIslemException.class, () -> servis.kovanSil(ahmet, ayseninKovani.getId()));
        servis.kovanSil(yonetici, ayseninKovani.getId());
        assertTrue(kovanDAO.tumu().isEmpty());
    }

    @Test
    @DisplayName("Arıcı yalnızca kendi kovanlarını görür")
    void gorunurKovanlar() throws Exception {
        servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 30, ZAMAN);
        servis.kovanEkle(ayse, yeniKovan("B-1", ayse.getId()), 30, ZAMAN);
        assertEquals(1, servis.gorunurKovanlar(ahmet).size());
        assertEquals(2, servis.gorunurKovanlar(yonetici).size());
    }

    @Test
    @DisplayName("Olmayan kovan silinmek istenirse KovanBulunamadiException fırlatılır")
    void olmayanKovanSilinemez() {
        KovanBulunamadiException hata = assertThrows(KovanBulunamadiException.class,
                () -> servis.kovanSil(yonetici, 999));
        assertEquals(999, hata.getKovanId());
    }

    @Test
    @DisplayName("Kovan bilgileri güncellenir")
    void kovanGuncellenir() throws Exception {
        Kovan kovan = servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 30, ZAMAN);
        Kovan guncel = new Kovan(kovan.getId(), "A-1 Yeni", "Muğla / Menteşe", ahmet.getId(),
                kovan.getKurulumTarihi(), kovan.getDurum());
        servis.kovanGuncelle(ahmet, guncel);
        Kovan okunan = kovanDAO.idIleBul(kovan.getId());
        assertEquals("A-1 Yeni", okunan.getAd());
        assertEquals("Muğla / Menteşe", okunan.getKonum());
    }

    @Test
    @DisplayName("Bakım tarihi kurulumdan önce olamaz, çerçeve sayısı sınırlıdır")
    void hataliBakimReddedilir() throws Exception {
        Kovan kovan = servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 30, ZAMAN);
        assertThrows(GecersizGirisException.class,
                () -> servis.bakimEkle(ahmet, kovan.getId(), KURULUM.minusDays(1), 8, true, ""));
        assertThrows(GecersizGirisException.class,
                () -> servis.bakimEkle(ahmet, kovan.getId(), KURULUM, -1, true, ""));
        assertThrows(GecersizGirisException.class,
                () -> servis.bakimEkle(ahmet, kovan.getId(), KURULUM, 41, true, ""));
        assertThrows(YetkisizIslemException.class,
                () -> servis.bakimEkle(ayse, kovan.getId(), KURULUM, 8, true, ""));
    }

    @Test
    @DisplayName("Geçerli bakım kaydı eklenir ve listelenir")
    void bakimKaydedilir() throws Exception {
        Kovan kovan = servis.kovanEkle(ahmet, yeniKovan("A-1", ahmet.getId()), 30, ZAMAN);
        servis.bakimEkle(ahmet, kovan.getId(), ZAMAN.toLocalDate(), 9, true, "  Ana arı görüldü.  ");
        List<Bakim> bakimlar = servis.bakimlar(kovan.getId());
        assertEquals(1, bakimlar.size());
        assertEquals("Ana arı görüldü.", bakimlar.get(0).getAciklama());
        assertEquals("Ahmet Yılmaz", bakimlar.get(0).getKullaniciAdSoyad());
    }
}
