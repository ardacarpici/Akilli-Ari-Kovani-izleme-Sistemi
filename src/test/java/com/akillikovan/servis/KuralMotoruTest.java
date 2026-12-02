package com.akillikovan.servis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.akillikovan.istisna.GecersizOlcumException;
import com.akillikovan.model.AgirlikSensoru;
import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.AlarmTuru;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.KovanDurumu;
import com.akillikovan.model.Mevsim;
import com.akillikovan.model.NemSensoru;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.SensorTuru;
import com.akillikovan.model.SicaklikSensoru;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KuralMotoruTest {

    private static final LocalDateTime OGLEN = LocalDateTime.of(2026, 12, 3, 13, 0);
    private static final LocalDateTime SABAH = LocalDateTime.of(2026, 12, 3, KuralMotoru.GUNLUK_KONTROL_SAATI, 0);
    private static final LocalDate YAKIN_BAKIM = LocalDate.of(2026, 12, 1);

    private final KuralMotoru motor = new KuralMotoru();

    private Kovan kovan(double sicaklik, double nem, double oncekiAgirlik, double agirlik) throws GecersizOlcumException {
        Kovan kovan = new Kovan(1, "Test", "Test", 1, LocalDate.of(2026, 1, 1), KovanDurumu.NORMAL);
        kovan.sensorEkle(new SicaklikSensoru(1, sicaklik));
        kovan.sensorEkle(new NemSensoru(2, nem));
        Sensor agirlikSensoru = new AgirlikSensoru(3, oncekiAgirlik);
        agirlikSensoru.degeriKaydet(agirlik);
        kovan.sensorEkle(agirlikSensoru);
        return kovan;
    }

    private static boolean alarmVar(List<Alarm> alarmlar, AlarmTuru tur, AlarmSeviyesi seviye) {
        for (Alarm alarm : alarmlar) {
            if (alarm.getTur() == tur && alarm.getSeviye() == seviye) {
                return true;
            }
        }
        return false;
    }

    private static boolean turVar(List<Alarm> alarmlar, AlarmTuru tur) {
        for (Alarm alarm : alarmlar) {
            if (alarm.getTur() == tur) {
                return true;
            }
        }
        return false;
    }

    @Test
    @DisplayName("Normal değerlerde alarm üretilmez")
    void normalDegerlerdeAlarmYok() throws GecersizOlcumException {
        List<Alarm> alarmlar = motor.degerlendir(kovan(34.5, 58, 30, 30.1), Mevsim.YAZ, OGLEN, YAKIN_BAKIM);
        assertTrue(alarmlar.isEmpty());
    }

    @Test
    @DisplayName("Sıcaklık tam eşikteyken alarm yok, eşiği geçince uyarı, kritik sınırda kritik")
    void sicaklikEsikleri() throws GecersizOlcumException {
        assertFalse(turVar(motor.degerlendir(kovan(36.0, 58, 30, 30), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.ASIRI_ISINMA));
        assertTrue(alarmVar(motor.degerlendir(kovan(36.1, 58, 30, 30), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.ASIRI_ISINMA, AlarmSeviyesi.UYARI));
        assertTrue(alarmVar(motor.degerlendir(kovan(38.0, 58, 30, 30), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.ASIRI_ISINMA, AlarmSeviyesi.KRITIK));
    }

    @Test
    @DisplayName("Düşük sıcaklık sınırı mevsime göre değişir")
    void dusukSicaklikMevsimeGore() throws GecersizOlcumException {
        assertFalse(turVar(motor.degerlendir(kovan(25, 58, 30, 30), Mevsim.KIS, OGLEN, YAKIN_BAKIM),
                AlarmTuru.DUSUK_SICAKLIK));
        assertTrue(alarmVar(motor.degerlendir(kovan(25, 58, 30, 30), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.DUSUK_SICAKLIK, AlarmSeviyesi.UYARI));
        assertTrue(alarmVar(motor.degerlendir(kovan(17, 58, 30, 30), Mevsim.KIS, OGLEN, YAKIN_BAKIM),
                AlarmTuru.DUSUK_SICAKLIK, AlarmSeviyesi.KRITIK));
    }

    @Test
    @DisplayName("Yüksek nem uyarı üretir")
    void yuksekNem() throws GecersizOlcumException {
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 80, 30, 30), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.YUKSEK_NEM, AlarmSeviyesi.UYARI));
    }

    @Test
    @DisplayName("Bir saatte 1,5 kg ve üzeri kayıp oğul şüphesi doğurur")
    void agirlikKaybiOgulAlarmi() throws GecersizOlcumException {
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 58, 30, 28.4), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.OGUL_SUPHESI, AlarmSeviyesi.KRITIK));
        assertFalse(turVar(motor.degerlendir(kovan(34.5, 58, 30, 28.8), Mevsim.YAZ, OGLEN, YAKIN_BAKIM),
                AlarmTuru.OGUL_SUPHESI));
    }

    @Test
    @DisplayName("İlkbaharda oğul eşiği daha hassastır")
    void ilkbahardaEsikHassas() throws GecersizOlcumException {
        assertTrue(turVar(motor.degerlendir(kovan(34.5, 58, 30, 28.8), Mevsim.ILKBAHAR, OGLEN, YAKIN_BAKIM),
                AlarmTuru.OGUL_SUPHESI));
    }

    @Test
    @DisplayName("Nektar akışı yalnızca ilkbahar ve yazda bildirilir")
    void nektarAkisi() throws GecersizOlcumException {
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 58, 30, 30.6), Mevsim.ILKBAHAR, OGLEN, YAKIN_BAKIM),
                AlarmTuru.NEKTAR_AKISI, AlarmSeviyesi.BILGI));
        assertFalse(turVar(motor.degerlendir(kovan(34.5, 58, 30, 30.6), Mevsim.KIS, OGLEN, YAKIN_BAKIM),
                AlarmTuru.NEKTAR_AKISI));
    }

    @Test
    @DisplayName("Arızalı sensörün değeri kurallarda kullanılmaz, arıza alarmı üretilir")
    void arizaliSensorAtlanir() throws GecersizOlcumException {
        Kovan kovan = kovan(40, 58, 30, 30);
        kovan.sensorBul(SensorTuru.SICAKLIK).setArizali(true);
        List<Alarm> alarmlar = motor.degerlendir(kovan, Mevsim.YAZ, OGLEN, YAKIN_BAKIM);
        assertTrue(turVar(alarmlar, AlarmTuru.SENSOR_ARIZASI));
        assertFalse(turVar(alarmlar, AlarmTuru.ASIRI_ISINMA));
    }

    @Test
    @DisplayName("Stok kontrolü yalnızca günlük kontrol saatinde çalışır")
    void gunlukKontrolSaati() throws GecersizOlcumException {
        assertFalse(turVar(motor.degerlendir(kovan(34.5, 58, 17, 17), Mevsim.KIS, OGLEN, YAKIN_BAKIM),
                AlarmTuru.BESLEME_GEREKLI));
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 58, 17, 17), Mevsim.KIS, SABAH, YAKIN_BAKIM),
                AlarmTuru.BESLEME_GEREKLI, AlarmSeviyesi.KRITIK));
    }

    @Test
    @DisplayName("Her mevsimin kendi stok kuralı vardır")
    void mevsimselStokKurallari() throws GecersizOlcumException {
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 58, 46, 46), Mevsim.YAZ, SABAH, YAKIN_BAKIM),
                AlarmTuru.HASAT_ZAMANI, AlarmSeviyesi.BILGI));
        assertTrue(alarmVar(motor.degerlendir(kovan(34.5, 58, 23, 23), Mevsim.SONBAHAR, SABAH, YAKIN_BAKIM),
                AlarmTuru.BESLEME_GEREKLI, AlarmSeviyesi.UYARI));
        assertFalse(turVar(motor.degerlendir(kovan(34.5, 58, 23, 23), Mevsim.KIS, SABAH, YAKIN_BAKIM),
                AlarmTuru.BESLEME_GEREKLI));
    }

    @Test
    @DisplayName("Bakım kaydı yoksa veya aralık aşıldıysa bakım uyarısı verilir")
    void bakimKontrolu() throws GecersizOlcumException {
        LocalDate onGunOnce = SABAH.toLocalDate().minusDays(10);
        assertTrue(turVar(motor.degerlendir(kovan(34.5, 58, 30, 30), Mevsim.KIS, SABAH, null),
                AlarmTuru.BAKIM_ZAMANI));
        assertTrue(turVar(motor.degerlendir(kovan(34.5, 58, 30, 30), Mevsim.YAZ, SABAH, onGunOnce),
                AlarmTuru.BAKIM_ZAMANI));
        assertFalse(turVar(motor.degerlendir(kovan(34.5, 58, 30, 30), Mevsim.KIS, SABAH, onGunOnce),
                AlarmTuru.BAKIM_ZAMANI));
    }

    @Test
    @DisplayName("Kovan durumu açık alarmların en yüksek seviyesine göre belirlenir")
    void durumHesaplama() {
        List<Alarm> alarmlar = new ArrayList<>();
        assertEquals(KovanDurumu.NORMAL, motor.durumHesapla(alarmlar));
        alarmlar.add(new Alarm(1, AlarmTuru.NEKTAR_AKISI, AlarmSeviyesi.BILGI, "-", OGLEN));
        assertEquals(KovanDurumu.NORMAL, motor.durumHesapla(alarmlar));
        alarmlar.add(new Alarm(1, AlarmTuru.YUKSEK_NEM, AlarmSeviyesi.UYARI, "-", OGLEN));
        assertEquals(KovanDurumu.UYARI, motor.durumHesapla(alarmlar));
        alarmlar.add(new Alarm(1, AlarmTuru.OGUL_SUPHESI, AlarmSeviyesi.KRITIK, "-", OGLEN));
        assertEquals(KovanDurumu.KRITIK, motor.durumHesapla(alarmlar));
    }
}
