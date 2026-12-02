package com.akillikovan.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.akillikovan.istisna.GecersizOlcumException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SensorTest {

    @Test
    @DisplayName("Fiziksel sınır dışındaki sıcaklık reddedilir, son değer değişmez")
    void sinirDisiSicaklikReddedilir() {
        Sensor sensor = new SicaklikSensoru(1, 34.5);
        GecersizOlcumException hata = assertThrows(GecersizOlcumException.class, () -> sensor.degeriKaydet(-100));
        assertEquals(SensorTuru.SICAKLIK, hata.getSensorTuru());
        assertEquals(34.5, sensor.getSonDeger(), 0.0001);
    }

    @Test
    @DisplayName("Yüzde yüzü aşan nem ve negatif ağırlık reddedilir")
    void imkansizDegerlerReddedilir() {
        assertThrows(GecersizOlcumException.class, () -> new NemSensoru(1, 58).degeriKaydet(150));
        assertThrows(GecersizOlcumException.class, () -> new AgirlikSensoru(1, 30).degeriKaydet(-2));
        assertThrows(GecersizOlcumException.class, () -> new AgirlikSensoru(1, 30).degeriKaydet(Double.NaN));
    }

    @Test
    @DisplayName("Saatlik değişim önceki ölçüme göre hesaplanır")
    void degisimHesaplanir() throws GecersizOlcumException {
        Sensor sensor = new AgirlikSensoru(1, 30.0);
        sensor.degeriKaydet(28.2);
        assertEquals(30.0, sensor.getOncekiDeger(), 0.0001);
        assertEquals(-1.8, sensor.getDegisim(), 0.0001);
    }

    @Test
    @DisplayName("Geçerli okuma arıza durumunu temizler")
    void gecerliOkumaArizayiTemizler() throws GecersizOlcumException {
        Sensor sensor = new SicaklikSensoru(1, 34.5);
        sensor.setArizali(true);
        sensor.degeriKaydet(35.0);
        assertFalse(sensor.isArizali());
    }

    @Test
    @DisplayName("Simülasyon arıza üretse bile geçersiz değer asla kaydedilmez")
    void simulasyonGecersizDegerKaydetmez() {
        for (SensorTuru tur : SensorTuru.values()) {
            Sensor sensor = SensorFabrikasi.olustur(tur, 1, SensorFabrikasi.varsayilanDeger(tur));
            int arizaSayisi = 0;
            for (int i = 0; i < 5000; i++) {
                try {
                    sensor.olc();
                } catch (GecersizOlcumException e) {
                    arizaSayisi++;
                }
                assertTrue(sensor.getSonDeger() >= sensor.getMinGecerli());
                assertTrue(sensor.getSonDeger() <= sensor.getMaxGecerli());
            }
            assertTrue(arizaSayisi > 0);
        }
    }

    @Test
    @DisplayName("Fabrika her tür için doğru alt sınıfı üretir")
    void fabrikaDogruSinifiUretir() {
        assertInstanceOf(SicaklikSensoru.class, SensorFabrikasi.olustur(SensorTuru.SICAKLIK, 1, 34));
        assertInstanceOf(NemSensoru.class, SensorFabrikasi.olustur(SensorTuru.NEM, 1, 60));
        assertInstanceOf(AgirlikSensoru.class, SensorFabrikasi.olustur(SensorTuru.AGIRLIK, 1, 30));
    }
}
