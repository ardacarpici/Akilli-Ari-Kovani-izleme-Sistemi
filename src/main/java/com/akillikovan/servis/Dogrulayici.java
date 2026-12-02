package com.akillikovan.servis;

import com.akillikovan.istisna.GecersizGirisException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Dogrulayici {

    public static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String KULLANICI_ADI_KALIBI = "[a-z0-9_]{3,20}";

    private Dogrulayici() {
    }

    public static String zorunluMetin(String deger, String alanAdi, int enFazlaUzunluk) throws GecersizGirisException {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizGirisException(alanAdi + " boş bırakılamaz.");
        }
        String temiz = deger.trim();
        if (temiz.length() > enFazlaUzunluk) {
            throw new GecersizGirisException(alanAdi + " en fazla " + enFazlaUzunluk + " karakter olabilir.");
        }
        return temiz;
    }

    public static double ondalikSayi(String metin, String alanAdi, double min, double max) throws GecersizGirisException {
        String temiz = zorunluMetin(metin, alanAdi, 20).replace(',', '.');
        double deger;
        try {
            deger = Double.parseDouble(temiz);
        } catch (NumberFormatException e) {
            throw new GecersizGirisException(alanAdi + " sayı olmalıdır (örnek: 32,5).");
        }
        if (Double.isNaN(deger) || Double.isInfinite(deger) || deger < min || deger > max) {
            throw new GecersizGirisException(alanAdi + " " + sayiYaz(min) + " ile " + sayiYaz(max) + " arasında olmalıdır.");
        }
        return deger;
    }

    public static int tamSayi(String metin, String alanAdi, int min, int max) throws GecersizGirisException {
        String temiz = zorunluMetin(metin, alanAdi, 10);
        int deger;
        try {
            deger = Integer.parseInt(temiz);
        } catch (NumberFormatException e) {
            throw new GecersizGirisException(alanAdi + " tam sayı olmalıdır.");
        }
        if (deger < min || deger > max) {
            throw new GecersizGirisException(alanAdi + " " + min + " ile " + max + " arasında olmalıdır.");
        }
        return deger;
    }

    public static LocalDate tarih(String metin, String alanAdi, LocalDate enGecTarih) throws GecersizGirisException {
        String temiz = zorunluMetin(metin, alanAdi, 10);
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(temiz, TARIH_BICIMI);
        } catch (DateTimeParseException e) {
            throw new GecersizGirisException(alanAdi + " gg.aa.yyyy biçiminde ve geçerli bir tarih olmalıdır (örnek: 05.12.2026).");
        }
        if (tarih.isAfter(enGecTarih)) {
            throw new GecersizGirisException(alanAdi + " " + enGecTarih.format(TARIH_BICIMI) + " tarihinden sonra olamaz.");
        }
        return tarih;
    }

    public static String kullaniciAdi(String metin) throws GecersizGirisException {
        String temiz = zorunluMetin(metin, "Kullanıcı adı", 20).toLowerCase(Locale.ROOT);
        if (!temiz.matches(KULLANICI_ADI_KALIBI)) {
            throw new GecersizGirisException(
                    "Kullanıcı adı 3-20 karakter olmalı; yalnızca küçük harf (a-z), rakam ve alt çizgi içerebilir.");
        }
        return temiz;
    }

    public static String sifre(String metin) throws GecersizGirisException {
        if (metin == null || metin.length() < 6) {
            throw new GecersizGirisException("Şifre en az 6 karakter olmalıdır.");
        }
        if (metin.length() > 50) {
            throw new GecersizGirisException("Şifre en fazla 50 karakter olabilir.");
        }
        return metin;
    }

    private static String sayiYaz(double sayi) {
        if (sayi == Math.rint(sayi)) {
            return String.valueOf((long) sayi);
        }
        return String.valueOf(sayi).replace('.', ',');
    }
}
