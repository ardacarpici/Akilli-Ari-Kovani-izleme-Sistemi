package com.akillikovan.veritabani;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.AlarmTuru;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AlarmDAO {

    private static final String SECIM = """
        SELECT a.id, a.kovan_id, a.tur, a.seviye, a.mesaj, a.zaman, a.okundu, k.ad AS kovan_adi
        FROM alarm a JOIN kovan k ON k.id = a.kovan_id""";

    private final Veritabani veritabani;

    public AlarmDAO(Veritabani veritabani) {
        this.veritabani = veritabani;
    }

    public void ekle(Alarm alarm) {
        String sql = "INSERT INTO alarm (kovan_id, tur, seviye, mesaj, zaman, okundu) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            komut.setInt(1, alarm.getKovanId());
            komut.setString(2, alarm.getTur().name());
            komut.setString(3, alarm.getSeviye().name());
            komut.setString(4, alarm.getMesaj());
            komut.setString(5, Veritabani.zamanYaz(alarm.getZaman()));
            komut.setInt(6, alarm.isOkundu() ? 1 : 0);
            komut.executeUpdate();
            alarm.setId(Veritabani.uretilenId(komut));
        } catch (SQLException e) {
            throw new VeriTabaniException("Alarm kaydedilemedi.", e);
        }
    }

    public boolean acikAlarmVarMi(int kovanId, AlarmTuru tur) {
        String sql = "SELECT COUNT(*) FROM alarm WHERE kovan_id = ? AND tur = ? AND okundu = 0";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setInt(1, kovanId);
            komut.setString(2, tur.name());
            try (ResultSet sonuc = komut.executeQuery()) {
                return sonuc.next() && sonuc.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Alarm kontrolü yapılamadı.", e);
        }
    }

    public List<Alarm> acikAlarmlar(int kovanId) {
        return sorgula(SECIM + " WHERE a.kovan_id = ? AND a.okundu = 0 ORDER BY a.zaman DESC, a.id DESC", kovanId);
    }

    public List<Alarm> listele(boolean sadeceOkunmamislar, int enFazla) {
        String kosul = sadeceOkunmamislar ? " WHERE a.okundu = 0" : "";
        return sorgula(SECIM + kosul + " ORDER BY a.zaman DESC, a.id DESC LIMIT ?", enFazla);
    }

    public void okunduIsaretle(int alarmId) {
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement("UPDATE alarm SET okundu = 1 WHERE id = ?")) {
            komut.setInt(1, alarmId);
            komut.executeUpdate();
        } catch (SQLException e) {
            throw new VeriTabaniException("Alarm güncellenemedi.", e);
        }
    }

    public void turuOkunduIsaretle(int kovanId, AlarmTuru tur) {
        String sql = "UPDATE alarm SET okundu = 1 WHERE kovan_id = ? AND tur = ? AND okundu = 0";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setInt(1, kovanId);
            komut.setString(2, tur.name());
            komut.executeUpdate();
        } catch (SQLException e) {
            throw new VeriTabaniException("Alarmlar güncellenemedi.", e);
        }
    }

    private List<Alarm> sorgula(String sql, Object... parametreler) {
        List<Alarm> alarmlar = new ArrayList<>();
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            for (int i = 0; i < parametreler.length; i++) {
                komut.setObject(i + 1, parametreler[i]);
            }
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    Alarm alarm = new Alarm(
                            satirlar.getInt("id"),
                            satirlar.getInt("kovan_id"),
                            AlarmTuru.valueOf(satirlar.getString("tur")),
                            AlarmSeviyesi.valueOf(satirlar.getString("seviye")),
                            satirlar.getString("mesaj"),
                            Veritabani.zamanOku(satirlar.getString("zaman")),
                            satirlar.getInt("okundu") == 1);
                    alarm.setKovanAdi(satirlar.getString("kovan_adi"));
                    alarmlar.add(alarm);
                }
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Alarmlar okunamadı.", e);
        }
        return alarmlar;
    }
}
