package com.akillikovan.servis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.akillikovan.istisna.GecersizGirisException;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DogrulayiciTest {

    private static final LocalDate BUGUN = LocalDate.of(2026, 12, 3);

    @Test
    @DisplayName("Boş veya sadece boşluktan oluşan metin reddedilir")
    void bosMetinReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.zorunluMetin("   ", "Kovan adı", 40));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.zorunluMetin(null, "Kovan adı", 40));
    }

    @Test
    @DisplayName("Metnin başındaki ve sonundaki boşluklar temizlenir")
    void metinKirpilir() throws GecersizGirisException {
        assertEquals("Kovan A-1", Dogrulayici.zorunluMetin("  Kovan A-1  ", "Kovan adı", 40));
    }

    @Test
    @DisplayName("Sınırdan uzun metin reddedilir")
    void uzunMetinReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.zorunluMetin("a".repeat(41), "Kovan adı", 40));
    }

    @Test
    @DisplayName("Sayı yerine harf girilirse çökmez, anlaşılır hata verir")
    void harfIcerenSayiReddedilir() {
        GecersizGirisException hata = assertThrows(GecersizGirisException.class,
                () -> Dogrulayici.ondalikSayi("otuz", "Başlangıç ağırlığı", 5, 150));
        assertTrue(hata.getMessage().contains("sayı olmalıdır"));
    }

    @Test
    @DisplayName("Virgüllü ondalık sayı kabul edilir")
    void virgulluSayiKabulEdilir() throws GecersizGirisException {
        assertEquals(32.5, Dogrulayici.ondalikSayi("32,5", "Ağırlık", 5, 150), 0.0001);
    }

    @Test
    @DisplayName("Aralık dışındaki ve NaN değerler reddedilir")
    void sinirDisiSayiReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.ondalikSayi("-3", "Ağırlık", 5, 150));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.ondalikSayi("150,1", "Ağırlık", 5, 150));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.ondalikSayi("NaN", "Ağırlık", 5, 150));
    }

    @Test
    @DisplayName("Sınır değerlerin kendisi kabul edilir")
    void sinirDegerleriKabulEdilir() throws GecersizGirisException {
        assertEquals(5.0, Dogrulayici.ondalikSayi("5", "Ağırlık", 5, 150), 0.0001);
        assertEquals(150.0, Dogrulayici.ondalikSayi("150", "Ağırlık", 5, 150), 0.0001);
    }

    @Test
    @DisplayName("Tam sayı beklenen alana ondalıklı değer girilemez")
    void ondalikliTamSayiReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tamSayi("10,5", "Çerçeve sayısı", 0, 40));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tamSayi("", "Çerçeve sayısı", 0, 40));
    }

    @Test
    @DisplayName("Takvimde olmayan veya yanlış biçimli tarih reddedilir")
    void gecersizTarihReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tarih("31.02.2026", "Tarih", BUGUN));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tarih("2026-12-01", "Tarih", BUGUN));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tarih("dün", "Tarih", BUGUN));
    }

    @Test
    @DisplayName("Gelecekteki tarih reddedilir")
    void gelecekTarihReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.tarih("04.12.2026", "Tarih", BUGUN));
    }

    @Test
    @DisplayName("Geçerli tarih doğru okunur")
    void gecerliTarihOkunur() throws GecersizGirisException {
        assertEquals(LocalDate.of(2026, 12, 3), Dogrulayici.tarih("03.12.2026", "Tarih", BUGUN));
    }

    @Test
    @DisplayName("Kullanıcı adı kurallara uymalı")
    void kullaniciAdiKurallari() throws GecersizGirisException {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.kullaniciAdi("ab"));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.kullaniciAdi("ali veli"));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.kullaniciAdi("ayşe"));
        assertEquals("mehmet_1", Dogrulayici.kullaniciAdi("Mehmet_1"));
    }

    @Test
    @DisplayName("Altı karakterden kısa şifre reddedilir")
    void kisaSifreReddedilir() {
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.sifre("12345"));
        assertThrows(GecersizGirisException.class, () -> Dogrulayici.sifre(null));
    }
}
