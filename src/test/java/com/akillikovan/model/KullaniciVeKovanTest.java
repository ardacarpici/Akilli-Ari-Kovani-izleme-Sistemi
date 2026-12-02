package com.akillikovan.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KullaniciVeKovanTest {

    private final Kullanici arici = new Arici(5, "ahmet", "x", "Ahmet Yılmaz");
    private final Kullanici yonetici = new Yonetici(1, "admin", "x", "Yönetici");

    @Test
    @DisplayName("Arıcı yalnızca kendi kovanını yönetebilir, yönetici hepsini")
    void yetkilerRoleGoreDegisir() {
        Kovan kendiKovani = new Kovan("A-1", "Muğla", 5, LocalDate.of(2026, 5, 1));
        Kovan baskasininKovani = new Kovan("B-1", "Rize", 9, LocalDate.of(2026, 5, 1));
        assertTrue(arici.kovanYonetebilirMi(kendiKovani));
        assertFalse(arici.kovanYonetebilirMi(baskasininKovani));
        assertTrue(yonetici.kovanYonetebilirMi(baskasininKovani));
        assertFalse(arici.kovanYonetebilirMi(null));
        assertFalse(arici.kullaniciYonetebilirMi());
        assertTrue(yonetici.kullaniciYonetebilirMi());
    }

    @Test
    @DisplayName("Bir kovana aynı türden ikinci sensör eklenemez")
    void ayniTurdenIkinciSensorEklenemez() {
        Kovan kovan = new Kovan("A-1", "Muğla", 5, LocalDate.of(2026, 5, 1));
        kovan.sensorEkle(new SicaklikSensoru(1, 34.5));
        assertThrows(IllegalStateException.class, () -> kovan.sensorEkle(new SicaklikSensoru(2, 34.5)));
        assertEquals(1, kovan.getSensorler().size());
        assertNull(kovan.sensorBul(SensorTuru.NEM));
    }

    @Test
    @DisplayName("Sensör listesi dışarıdan değiştirilemez")
    void sensorListesiKorunur() {
        Kovan kovan = new Kovan("A-1", "Muğla", 5, LocalDate.of(2026, 5, 1));
        assertThrows(UnsupportedOperationException.class, () -> kovan.getSensorler().add(new NemSensoru(1, 58)));
    }

    @Test
    @DisplayName("Mevsim aya göre belirlenir, geçersiz ay reddedilir")
    void mevsimAydanBulunur() {
        assertEquals(Mevsim.KIS, Mevsim.aydan(12));
        assertEquals(Mevsim.ILKBAHAR, Mevsim.aydan(4));
        assertEquals(Mevsim.YAZ, Mevsim.aydan(8));
        assertEquals(Mevsim.SONBAHAR, Mevsim.aydan(11));
        assertThrows(IllegalArgumentException.class, () -> Mevsim.aydan(13));
    }
}
