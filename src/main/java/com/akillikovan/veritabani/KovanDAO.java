package com.akillikovan.veritabani;

import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.KovanDurumu;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.SensorFabrikasi;
import com.akillikovan.model.SensorTuru;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class KovanDAO {

    private static final String SECIM = """
        SELECT k.id, k.ad, k.konum, k.arici_id, k.kurulum_tarihi, k.durum, u.ad_soyad AS arici_adi
        FROM kovan k JOIN kullanici u ON u.id = k.arici_id""";

    private static final String SENSOR_SECIMI = """
        SELECT s.id, s.tur,
               (SELECT o.deger FROM olcum o WHERE o.sensor_id = s.id
                ORDER BY o.zaman DESC, o.id DESC LIMIT 1) AS son_deger
        FROM sensor s WHERE s.kovan_id = ? ORDER BY s.id""";

    private final Veritabani veritabani;

    public KovanDAO(Veritabani veritabani) {
        this.veritabani = veritabani;
    }

    public void ekle(Kovan kovan, LocalDateTime ilkOlcumZamani) {
        String kovanSql = "INSERT INTO kovan (ad, konum, arici_id, kurulum_tarihi, durum) VALUES (?, ?, ?, ?, ?)";
        String sensorSql = "INSERT INTO sensor (kovan_id, tur) VALUES (?, ?)";
        String olcumSql = "INSERT INTO olcum (sensor_id, deger, zaman) VALUES (?, ?, ?)";
        try (Connection baglanti = veritabani.baglantiAc()) {
            baglanti.setAutoCommit(false);
            try (PreparedStatement kovanKomutu = baglanti.prepareStatement(kovanSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement sensorKomutu = baglanti.prepareStatement(sensorSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement olcumKomutu = baglanti.prepareStatement(olcumSql)) {
                kovanKomutu.setString(1, kovan.getAd());
                kovanKomutu.setString(2, kovan.getKonum());
                kovanKomutu.setInt(3, kovan.getAriciId());
                kovanKomutu.setString(4, Veritabani.tarihYaz(kovan.getKurulumTarihi()));
                kovanKomutu.setString(5, kovan.getDurum().name());
                kovanKomutu.executeUpdate();
                kovan.setId(Veritabani.uretilenId(kovanKomutu));

                for (Sensor sensor : kovan.getSensorler()) {
                    sensorKomutu.setInt(1, kovan.getId());
                    sensorKomutu.setString(2, sensor.getTur().name());
                    sensorKomutu.executeUpdate();
                    sensor.setId(Veritabani.uretilenId(sensorKomutu));

                    olcumKomutu.setInt(1, sensor.getId());
                    olcumKomutu.setDouble(2, sensor.getSonDeger());
                    olcumKomutu.setString(3, Veritabani.zamanYaz(ilkOlcumZamani));
                    olcumKomutu.executeUpdate();
                }
                baglanti.commit();
            } catch (SQLException e) {
                baglanti.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovan kaydedilemedi.", e);
        }
    }

    public void guncelle(Kovan kovan) throws KovanBulunamadiException {
        String sql = "UPDATE kovan SET ad = ?, konum = ?, arici_id = ? WHERE id = ?";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setString(1, kovan.getAd());
            komut.setString(2, kovan.getKonum());
            komut.setInt(3, kovan.getAriciId());
            komut.setInt(4, kovan.getId());
            if (komut.executeUpdate() == 0) {
                throw new KovanBulunamadiException(kovan.getId());
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovan güncellenemedi.", e);
        }
    }

    public void durumGuncelle(int kovanId, KovanDurumu durum) {
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement("UPDATE kovan SET durum = ? WHERE id = ?")) {
            komut.setString(1, durum.name());
            komut.setInt(2, kovanId);
            komut.executeUpdate();
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovan durumu güncellenemedi.", e);
        }
    }

    public void sil(int kovanId) throws KovanBulunamadiException {
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement("DELETE FROM kovan WHERE id = ?")) {
            komut.setInt(1, kovanId);
            if (komut.executeUpdate() == 0) {
                throw new KovanBulunamadiException(kovanId);
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovan silinemedi.", e);
        }
    }

    public Kovan idIleBul(int kovanId) throws KovanBulunamadiException {
        List<Kovan> sonuc = sorgula(SECIM + " WHERE k.id = ?", kovanId);
        if (sonuc.isEmpty()) {
            throw new KovanBulunamadiException(kovanId);
        }
        return sonuc.get(0);
    }

    public List<Kovan> tumu() {
        return sorgula(SECIM + " ORDER BY k.ad");
    }

    public boolean adKullaniliyorMu(int ariciId, String ad, int haricTutulacakKovanId) {
        String sql = "SELECT COUNT(*) FROM kovan WHERE arici_id = ? AND ad = ? COLLATE NOCASE AND id <> ?";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setInt(1, ariciId);
            komut.setString(2, ad);
            komut.setInt(3, haricTutulacakKovanId);
            try (ResultSet sonuc = komut.executeQuery()) {
                return sonuc.next() && sonuc.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovan adı kontrol edilemedi.", e);
        }
    }

    private List<Kovan> sorgula(String sql, Object... parametreler) {
        List<Kovan> kovanlar = new ArrayList<>();
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            for (int i = 0; i < parametreler.length; i++) {
                komut.setObject(i + 1, parametreler[i]);
            }
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    Kovan kovan = new Kovan(
                            satirlar.getInt("id"),
                            satirlar.getString("ad"),
                            satirlar.getString("konum"),
                            satirlar.getInt("arici_id"),
                            Veritabani.tarihOku(satirlar.getString("kurulum_tarihi")),
                            KovanDurumu.valueOf(satirlar.getString("durum")));
                    kovan.setAriciAdi(satirlar.getString("arici_adi"));
                    kovanlar.add(kovan);
                }
            }
            for (Kovan kovan : kovanlar) {
                sensorleriYukle(baglanti, kovan);
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kovanlar okunamadı.", e);
        }
        return kovanlar;
    }

    private void sensorleriYukle(Connection baglanti, Kovan kovan) throws SQLException {
        try (PreparedStatement komut = baglanti.prepareStatement(SENSOR_SECIMI)) {
            komut.setInt(1, kovan.getId());
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    SensorTuru tur = SensorTuru.valueOf(satirlar.getString("tur"));
                    double sonDeger = satirlar.getDouble("son_deger");
                    if (satirlar.wasNull()) {
                        sonDeger = SensorFabrikasi.varsayilanDeger(tur);
                    }
                    kovan.sensorEkle(SensorFabrikasi.olustur(tur, satirlar.getInt("id"), sonDeger));
                }
            }
        }
    }
}
