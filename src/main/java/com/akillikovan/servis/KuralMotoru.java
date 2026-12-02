package com.akillikovan.servis;

import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.AlarmTuru;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.KovanDurumu;
import com.akillikovan.model.Mevsim;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.SensorTuru;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KuralMotoru {

    public static final double UST_SICAKLIK = 36.0;
    public static final double KRITIK_SICAKLIK = 38.0;
    public static final double KULUCKA_ALT_SICAKLIK = 32.0;
    public static final double KIS_ALT_SICAKLIK = 18.0;
    public static final double UST_NEM = 75.0;
    public static final double OGUL_KAYIP_ESIGI = 1.5;
    public static final double ILKBAHAR_OGUL_KAYIP_ESIGI = 1.0;
    public static final double NEKTAR_ARTIS_ESIGI = 0.5;
    public static final double HASAT_AGIRLIGI = 45.0;
    public static final double STOK_ALT_AGIRLIGI = 25.0;
    public static final double KIS_KRITIK_AGIRLIGI = 20.0;
    public static final int GUNLUK_KONTROL_SAATI = 8;

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    public List<Alarm> degerlendir(Kovan kovan, Mevsim mevsim, LocalDateTime zaman, LocalDate sonBakimTarihi) {
        List<Alarm> alarmlar = new ArrayList<>();
        for (Sensor sensor : kovan.getSensorler()) {
            if (sensor.isArizali()) {
                alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.SENSOR_ARIZASI, AlarmSeviyesi.UYARI,
                        sensor.getTur().getEtiket() + " sensöründen geçerli veri alınamıyor, bağlantıyı kontrol edin.",
                        zaman));
                continue;
            }
            switch (sensor.getTur()) {
                case SICAKLIK -> sicaklikKontrol(kovan, sensor.getSonDeger(), mevsim, zaman, alarmlar);
                case NEM -> nemKontrol(kovan, sensor.getSonDeger(), zaman, alarmlar);
                case AGIRLIK -> agirlikDegisimiKontrol(kovan, sensor.getDegisim(), mevsim, zaman, alarmlar);
            }
        }
        if (zaman.getHour() == GUNLUK_KONTROL_SAATI) {
            stokKontrol(kovan, mevsim, zaman, alarmlar);
            bakimKontrol(kovan, sonBakimTarihi, mevsim, zaman, alarmlar);
        }
        return alarmlar;
    }

    public KovanDurumu durumHesapla(List<Alarm> acikAlarmlar) {
        KovanDurumu durum = KovanDurumu.NORMAL;
        for (Alarm alarm : acikAlarmlar) {
            if (alarm.getSeviye() == AlarmSeviyesi.KRITIK) {
                return KovanDurumu.KRITIK;
            }
            if (alarm.getSeviye() == AlarmSeviyesi.UYARI) {
                durum = KovanDurumu.UYARI;
            }
        }
        return durum;
    }

    public static int bakimAraligiGun(Mevsim mevsim) {
        return switch (mevsim) {
            case ILKBAHAR, YAZ -> 10;
            case SONBAHAR -> 21;
            case KIS -> 45;
        };
    }

    private void sicaklikKontrol(Kovan kovan, double sicaklik, Mevsim mevsim, LocalDateTime zaman, List<Alarm> alarmlar) {
        double altSinir = (mevsim == Mevsim.KIS) ? KIS_ALT_SICAKLIK : KULUCKA_ALT_SICAKLIK;
        if (sicaklik >= KRITIK_SICAKLIK) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.ASIRI_ISINMA, AlarmSeviyesi.KRITIK,
                    bicimle("İç sıcaklık %.1f °C: koloni ısı stresinde, kovanı gölgeleyin ve havalandırmayı açın.", sicaklik),
                    zaman));
        } else if (sicaklik > UST_SICAKLIK) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.ASIRI_ISINMA, AlarmSeviyesi.UYARI,
                    bicimle("İç sıcaklık %.1f °C: normalin üzerinde, havalandırmayı kontrol edin.", sicaklik),
                    zaman));
        } else if (sicaklik < altSinir) {
            AlarmSeviyesi seviye = (mevsim == Mevsim.KIS) ? AlarmSeviyesi.KRITIK : AlarmSeviyesi.UYARI;
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.DUSUK_SICAKLIK, seviye,
                    bicimle("İç sıcaklık %.1f °C: %s için çok düşük.", sicaklik,
                            mevsim == Mevsim.KIS ? "kış salkımı" : "kuluçka alanı"),
                    zaman));
        }
    }

    private void nemKontrol(Kovan kovan, double nem, LocalDateTime zaman, List<Alarm> alarmlar) {
        if (nem > UST_NEM) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.YUKSEK_NEM, AlarmSeviyesi.UYARI,
                    bicimle("Kovan içi nem %%%.0f: küf ve hastalık riski, havalandırmayı artırın.", nem),
                    zaman));
        }
    }

    private void agirlikDegisimiKontrol(Kovan kovan, double degisim, Mevsim mevsim, LocalDateTime zaman,
                                        List<Alarm> alarmlar) {
        double kayipEsigi = (mevsim == Mevsim.ILKBAHAR) ? ILKBAHAR_OGUL_KAYIP_ESIGI : OGUL_KAYIP_ESIGI;
        boolean nektarMevsimi = mevsim == Mevsim.ILKBAHAR || mevsim == Mevsim.YAZ;
        if (-degisim >= kayipEsigi) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.OGUL_SUPHESI, AlarmSeviyesi.KRITIK,
                    bicimle("Son bir saatte %.1f kg kayıp: oğul verme veya hırsızlık şüphesi, kovanı kontrol edin.", -degisim),
                    zaman));
        } else if (nektarMevsimi && degisim >= NEKTAR_ARTIS_ESIGI) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.NEKTAR_AKISI, AlarmSeviyesi.BILGI,
                    bicimle("Son bir saatte %.1f kg artış: güçlü nektar akışı var, ballık eklemeyi düşünün.", degisim),
                    zaman));
        }
    }

    private void stokKontrol(Kovan kovan, Mevsim mevsim, LocalDateTime zaman, List<Alarm> alarmlar) {
        Sensor agirlikSensoru = kovan.sensorBul(SensorTuru.AGIRLIK);
        if (agirlikSensoru == null || agirlikSensoru.isArizali()) {
            return;
        }
        double agirlik = agirlikSensoru.getSonDeger();
        switch (mevsim) {
            case ILKBAHAR -> {
                if (agirlik < STOK_ALT_AGIRLIGI) {
                    alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.BESLEME_GEREKLI, AlarmSeviyesi.UYARI,
                            bicimle("Kovan %.1f kg: ilkbahar gelişimi için stok düşük, teşvik beslemesi önerilir.", agirlik),
                            zaman));
                }
            }
            case YAZ -> {
                if (agirlik >= HASAT_AGIRLIGI) {
                    alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.HASAT_ZAMANI, AlarmSeviyesi.BILGI,
                            bicimle("Kovan %.1f kg'a ulaştı: bal hasadı planlanabilir.", agirlik),
                            zaman));
                }
            }
            case SONBAHAR -> {
                if (agirlik < STOK_ALT_AGIRLIGI) {
                    alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.BESLEME_GEREKLI, AlarmSeviyesi.UYARI,
                            bicimle("Kovan %.1f kg: kış öncesi stok yetersiz, şurupla besleme önerilir.", agirlik),
                            zaman));
                }
            }
            case KIS -> {
                if (agirlik < KIS_KRITIK_AGIRLIGI) {
                    alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.BESLEME_GEREKLI, AlarmSeviyesi.KRITIK,
                            bicimle("Kovan %.1f kg: kış stoku tükeniyor, acil kek/fondan desteği verin.", agirlik),
                            zaman));
                }
            }
        }
    }

    private void bakimKontrol(Kovan kovan, LocalDate sonBakimTarihi, Mevsim mevsim, LocalDateTime zaman,
                              List<Alarm> alarmlar) {
        int aralik = bakimAraligiGun(mevsim);
        if (sonBakimTarihi == null) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.BAKIM_ZAMANI, AlarmSeviyesi.UYARI,
                    "Bu kovan için henüz bakım kaydı girilmemiş.", zaman));
            return;
        }
        long gecenGun = ChronoUnit.DAYS.between(sonBakimTarihi, zaman.toLocalDate());
        if (gecenGun >= aralik) {
            alarmlar.add(new Alarm(kovan.getId(), AlarmTuru.BAKIM_ZAMANI, AlarmSeviyesi.UYARI,
                    bicimle("Son bakımın üzerinden %d gün geçti (%s için önerilen aralık: %d gün).",
                            gecenGun, mevsim.getEtiket().toLowerCase(TR), aralik),
                    zaman));
        }
    }

    private static String bicimle(String kalip, Object... degerler) {
        return String.format(TR, kalip, degerler);
    }
}
