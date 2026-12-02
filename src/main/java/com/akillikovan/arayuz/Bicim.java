package com.akillikovan.arayuz;

import com.akillikovan.model.SensorTuru;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Bicim {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter ZAMAN = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter KISA_ZAMAN = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private Bicim() {
    }

    public static String tarih(LocalDate tarih) {
        return tarih == null ? "-" : tarih.format(TARIH);
    }

    public static String zaman(LocalDateTime zaman) {
        return zaman == null ? "-" : zaman.format(ZAMAN);
    }

    public static String kisaZaman(LocalDateTime zaman) {
        return zaman.format(KISA_ZAMAN);
    }

    public static String sayi(double deger) {
        return String.format(TR, "%.1f", deger);
    }

    public static String deger(SensorTuru tur, double deger) {
        if (tur == SensorTuru.NEM) {
            return "%" + sayi(deger);
        }
        return sayi(deger) + " " + tur.getBirim();
    }

    public static String degisim(double fark) {
        double yuvarlanmis = Math.round(fark * 10.0) / 10.0;
        if (yuvarlanmis > 0) {
            return "+" + sayi(yuvarlanmis);
        }
        return sayi(yuvarlanmis);
    }
}
