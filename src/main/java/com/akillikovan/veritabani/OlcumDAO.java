package com.akillikovan.veritabani;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Olcum;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OlcumDAO {

    private final Veritabani veritabani;

    public OlcumDAO(Veritabani veritabani) {
        this.veritabani = veritabani;
    }

    public void topluEkle(List<Olcum> olcumler) {
        if (olcumler.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO olcum (sensor_id, deger, zaman) VALUES (?, ?, ?)";
        try (Connection baglanti = veritabani.baglantiAc()) {
            baglanti.setAutoCommit(false);
            try (PreparedStatement komut = baglanti.prepareStatement(sql)) {
                for (Olcum olcum : olcumler) {
                    komut.setInt(1, olcum.getSensorId());
                    komut.setDouble(2, olcum.getDeger());
                    komut.setString(3, Veritabani.zamanYaz(olcum.getZaman()));
                    komut.addBatch();
                }
                komut.executeBatch();
                baglanti.commit();
            } catch (SQLException e) {
                baglanti.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Ölçümler kaydedilemedi.", e);
        }
    }

    public List<Olcum> sonOlcumler(int sensorId, int adet) {
        String sql = "SELECT id, sensor_id, deger, zaman FROM olcum WHERE sensor_id = ? "
                + "ORDER BY zaman DESC, id DESC LIMIT ?";
        List<Olcum> olcumler = new ArrayList<>();
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setInt(1, sensorId);
            komut.setInt(2, adet);
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    olcumler.add(new Olcum(
                            satirlar.getInt("id"),
                            satirlar.getInt("sensor_id"),
                            satirlar.getDouble("deger"),
                            Veritabani.zamanOku(satirlar.getString("zaman"))));
                }
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Ölçüm geçmişi okunamadı.", e);
        }
        Collections.reverse(olcumler);
        return olcumler;
    }

    public LocalDateTime enSonZaman() {
        try (Connection baglanti = veritabani.baglantiAc();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery("SELECT MAX(zaman) FROM olcum")) {
            if (sonuc.next() && sonuc.getString(1) != null) {
                return Veritabani.zamanOku(sonuc.getString(1));
            }
            return null;
        } catch (SQLException e) {
            throw new VeriTabaniException("Son ölçüm zamanı okunamadı.", e);
        }
    }

    public int sayi() {
        try (Connection baglanti = veritabani.baglantiAc();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery("SELECT COUNT(*) FROM olcum")) {
            return sonuc.next() ? sonuc.getInt(1) : 0;
        } catch (SQLException e) {
            throw new VeriTabaniException("Ölçüm sayısı okunamadı.", e);
        }
    }
}
