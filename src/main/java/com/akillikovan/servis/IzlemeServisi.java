package com.akillikovan.servis;

import com.akillikovan.istisna.GecersizOlcumException;
import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmTuru;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Mevsim;
import com.akillikovan.model.Olcum;
import com.akillikovan.model.Sensor;
import com.akillikovan.veritabani.AlarmDAO;
import com.akillikovan.veritabani.BakimDAO;
import com.akillikovan.veritabani.KovanDAO;
import com.akillikovan.veritabani.OlcumDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IzlemeServisi {

    public static final int MAKS_OLCUM_DENEMESI = 3;
    public static final int ALARM_LISTE_SINIRI = 300;

    private final KovanDAO kovanDAO;
    private final OlcumDAO olcumDAO;
    private final AlarmDAO alarmDAO;
    private final BakimDAO bakimDAO;
    private final KuralMotoru kuralMotoru;
    private LocalDateTime simulasyonZamani;
    private Mevsim secilenMevsim;

    public IzlemeServisi(KovanDAO kovanDAO, OlcumDAO olcumDAO, AlarmDAO alarmDAO, BakimDAO bakimDAO,
                         KuralMotoru kuralMotoru) {
        this.kovanDAO = kovanDAO;
        this.olcumDAO = olcumDAO;
        this.alarmDAO = alarmDAO;
        this.bakimDAO = bakimDAO;
        this.kuralMotoru = kuralMotoru;
        LocalDateTime sonOlcumZamani = olcumDAO.enSonZaman();
        this.simulasyonZamani = (sonOlcumZamani != null)
                ? sonOlcumZamani
                : LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);
    }

    public TurSonucu birSaatIlerle() {
        simulasyonZamani = simulasyonZamani.plusHours(1);
        Mevsim mevsim = getAktifMevsim();
        List<Kovan> kovanlar = kovanDAO.tumu();
        List<Olcum> olcumler = new ArrayList<>();
        int arizaliSensor = 0;

        for (Kovan kovan : kovanlar) {
            for (Sensor sensor : kovan.getSensorler()) {
                if (guvenliOlc(sensor)) {
                    olcumler.add(new Olcum(sensor.getId(), sensor.getSonDeger(), simulasyonZamani));
                } else {
                    arizaliSensor++;
                }
            }
        }
        olcumDAO.topluEkle(olcumler);

        int yeniAlarm = 0;
        for (Kovan kovan : kovanlar) {
            LocalDate sonBakim = bakimDAO.sonBakimTarihi(kovan.getId());
            List<Alarm> adayAlarmlar = kuralMotoru.degerlendir(kovan, mevsim, simulasyonZamani, sonBakim);
            for (Alarm alarm : adayAlarmlar) {
                if (!alarmDAO.acikAlarmVarMi(kovan.getId(), alarm.getTur())) {
                    alarmDAO.ekle(alarm);
                    yeniAlarm++;
                }
            }
            durumYenile(kovan.getId());
        }
        return new TurSonucu(simulasyonZamani, olcumler.size(), arizaliSensor, yeniAlarm);
    }

    public void alarmOkunduIsaretle(Alarm alarm) {
        alarmDAO.okunduIsaretle(alarm.getId());
        alarm.setOkundu(true);
        durumYenile(alarm.getKovanId());
    }

    public void bakimYapildi(int kovanId) {
        alarmDAO.turuOkunduIsaretle(kovanId, AlarmTuru.BAKIM_ZAMANI);
        durumYenile(kovanId);
    }

    public List<Alarm> gorunurAlarmlar(List<Kovan> gorunurKovanlar, boolean sadeceOkunmamislar) {
        Set<Integer> kovanNumaralari = new HashSet<>();
        for (Kovan kovan : gorunurKovanlar) {
            kovanNumaralari.add(kovan.getId());
        }
        List<Alarm> sonuc = new ArrayList<>();
        for (Alarm alarm : alarmDAO.listele(sadeceOkunmamislar, ALARM_LISTE_SINIRI)) {
            if (kovanNumaralari.contains(alarm.getKovanId())) {
                sonuc.add(alarm);
            }
        }
        return sonuc;
    }

    public List<Olcum> sonOlcumler(Sensor sensor, int adet) {
        return olcumDAO.sonOlcumler(sensor.getId(), adet);
    }

    public Mevsim getAktifMevsim() {
        if (secilenMevsim != null) {
            return secilenMevsim;
        }
        return Mevsim.aydan(simulasyonZamani.getMonthValue());
    }

    public void setSecilenMevsim(Mevsim secilenMevsim) {
        this.secilenMevsim = secilenMevsim;
    }

    public LocalDateTime getSimulasyonZamani() {
        return simulasyonZamani;
    }

    private boolean guvenliOlc(Sensor sensor) {
        int deneme = 0;
        while (deneme < MAKS_OLCUM_DENEMESI) {
            try {
                sensor.olc();
                return true;
            } catch (GecersizOlcumException e) {
                deneme++;
            }
        }
        sensor.setArizali(true);
        return false;
    }

    private void durumYenile(int kovanId) {
        kovanDAO.durumGuncelle(kovanId, kuralMotoru.durumHesapla(alarmDAO.acikAlarmlar(kovanId)));
    }
}
