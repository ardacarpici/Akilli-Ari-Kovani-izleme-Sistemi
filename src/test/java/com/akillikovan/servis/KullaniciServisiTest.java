package com.akillikovan.servis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.akillikovan.TestVeritabani;
import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Kullanici;
import com.akillikovan.model.Yonetici;
import com.akillikovan.veritabani.KullaniciDAO;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KullaniciServisiTest {

    private TestVeritabani testVeritabani;
    private KullaniciServisi servis;
    private Yonetici yonetici;
    private Arici ahmet;

    @BeforeEach
    void hazirla() throws IOException {
        testVeritabani = new TestVeritabani();
        KullaniciDAO kullaniciDAO = new KullaniciDAO(testVeritabani.getVeritabani());
        yonetici = new Yonetici(0, "admin", SifreYardimcisi.hashle("admin123"), "Sistem Yöneticisi");
        ahmet = new Arici(0, "ahmet", SifreYardimcisi.hashle("arici123"), "Ahmet Yılmaz");
        kullaniciDAO.ekle(yonetici);
        kullaniciDAO.ekle(ahmet);
        servis = new KullaniciServisi(kullaniciDAO);
    }

    @AfterEach
    void temizle() throws IOException {
        testVeritabani.sil();
    }

    @Test
    @DisplayName("Doğru bilgilerle giriş yapılır ve doğru alt sınıf döner")
    void dogruGiris() throws GecersizGirisException {
        Kullanici kullanici = servis.girisYap("ahmet", "arici123");
        assertInstanceOf(Arici.class, kullanici);
        assertInstanceOf(Yonetici.class, servis.girisYap("  ADMIN ", "admin123"));
    }

    @Test
    @DisplayName("Yanlış şifre, olmayan kullanıcı ve boş alanlar reddedilir")
    void hataliGiris() {
        assertThrows(GecersizGirisException.class, () -> servis.girisYap("ahmet", "yanlis"));
        assertThrows(GecersizGirisException.class, () -> servis.girisYap("mehmet", "arici123"));
        assertThrows(GecersizGirisException.class, () -> servis.girisYap("", "arici123"));
        assertThrows(GecersizGirisException.class, () -> servis.girisYap("ahmet", ""));
    }

    @Test
    @DisplayName("Arıcı yeni kullanıcı ekleyemez")
    void ariciKullaniciEkleyemez() {
        assertThrows(YetkisizIslemException.class,
                () -> servis.ariciEkle(ahmet, "veli", "Veli Kaya", "sifre123"));
    }

    @Test
    @DisplayName("Yönetici arıcı ekler, aynı kullanıcı adı ikinci kez alınamaz")
    void yoneticiAriciEkler() throws Exception {
        servis.ariciEkle(yonetici, "Veli_K", "Veli Kaya", "sifre123");
        assertEquals("Veli Kaya", servis.girisYap("veli_k", "sifre123").getAdSoyad());
        assertThrows(GecersizGirisException.class,
                () -> servis.ariciEkle(yonetici, "veli_k", "Başka Biri", "sifre123"));
        assertEquals(2, servis.aricilar().size());
    }
}
