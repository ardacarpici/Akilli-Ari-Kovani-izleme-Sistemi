package com.akillikovan.veritabani;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Bakim;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BakimDAO {

    private final Veritabani veritabani;

    public BakimDAO(Veritabani veritabani) {
        this.veritabani = veritabani;
    }

    public void ekle(Bakim bakim) {
        String sql = "INSERT INTO bakim (kovan_id, kullanici_id, tarih, cerceve_sayisi, ana_ari_goruldu, aciklama) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            komut.setInt(1, bakim.getKovanId());
            komut.setInt(2, bakim.getKullaniciId());
            komut.setString(3, Veritabani.tarihYaz(bakim.getTarih()));
            komut.setInt(4, bakim.getCerceveSayisi());
            komut.setInt(5, bakim.isAnaAriGoruldu() ? 1 : 0);
            komut.setString(6, bakim.getAciklama());
            komut.executeUpdate();
            bakim.setId(Veritabani.uretilenId(komut));
        } catch (SQLException e) {
            throw new VeriTabaniException("Bakım kaydı eklenemedi.", e);
        }
    }

    public List<Bakim> kovaninBakimlari(int kovanId) {
        String sql = """
            SELECT b.id, b.kovan_id, b.kullanici_id, b.tarih, b.cerceve_sayisi, b.ana_ari_goruldu,
                   b.aciklama, u.ad_soyad
            FROM bakim b JOIN kullanici u ON u.id = b.kullanici_id
            WHERE b.kovan_id = ? ORDER BY b.tarih DESC, b.id DESC""";
        List<Bakim> bakimlar = new ArrayList<>();
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            komut.setInt(1, kovanId);
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    Bakim bakim = new Bakim(
                            satirlar.getInt("id"),
                            satirlar.getInt("kovan_id"),
                            satirlar.getInt("kullanici_id"),
                            Veritabani.tarihOku(satirlar.getString("tarih")),
                            satirlar.getInt("cerceve_sayisi"),
                            satirlar.getInt("ana_ari_goruldu") == 1,
                            satirlar.getString("aciklama"));
                    bakim.setKullaniciAdSoyad(satirlar.getString("ad_soyad"));
                    bakimlar.add(bakim);
                }
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Bakım kayıtları okunamadı.", e);
        }
        return bakimlar;
    }

    public LocalDate sonBakimTarihi(int kovanId) {
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement("SELECT MAX(tarih) FROM bakim WHERE kovan_id = ?")) {
            komut.setInt(1, kovanId);
            try (ResultSet sonuc = komut.executeQuery()) {
                if (sonuc.next() && sonuc.getString(1) != null) {
                    return Veritabani.tarihOku(sonuc.getString(1));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Son bakım tarihi okunamadı.", e);
        }
    }
}
