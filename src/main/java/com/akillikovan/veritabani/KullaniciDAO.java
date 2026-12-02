package com.akillikovan.veritabani;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Arici;
import com.akillikovan.model.Kullanici;
import com.akillikovan.model.Yonetici;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDAO {

    private static final String SECIM = "SELECT id, kullanici_adi, sifre_hash, ad_soyad, rol FROM kullanici";

    private final Veritabani veritabani;

    public KullaniciDAO(Veritabani veritabani) {
        this.veritabani = veritabani;
    }

    public void ekle(Kullanici kullanici) {
        String sql = "INSERT INTO kullanici (kullanici_adi, sifre_hash, ad_soyad, rol) VALUES (?, ?, ?, ?)";
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            komut.setString(1, kullanici.getKullaniciAdi());
            komut.setString(2, kullanici.getSifreHash());
            komut.setString(3, kullanici.getAdSoyad());
            komut.setString(4, kullanici.getRol());
            komut.executeUpdate();
            kullanici.setId(Veritabani.uretilenId(komut));
        } catch (SQLException e) {
            throw new VeriTabaniException("Kullanıcı kaydedilemedi.", e);
        }
    }

    public Kullanici kullaniciAdiIleBul(String kullaniciAdi) {
        List<Kullanici> sonuc = sorgula(SECIM + " WHERE kullanici_adi = ?", kullaniciAdi);
        return sonuc.isEmpty() ? null : sonuc.get(0);
    }

    public boolean kullaniciAdiVarMi(String kullaniciAdi) {
        return kullaniciAdiIleBul(kullaniciAdi) != null;
    }

    public List<Kullanici> tumu() {
        return sorgula(SECIM + " ORDER BY rol DESC, ad_soyad");
    }

    public List<Kullanici> aricilar() {
        return sorgula(SECIM + " WHERE rol = ? ORDER BY ad_soyad", Arici.ROL);
    }

    public int sayi() {
        try (Connection baglanti = veritabani.baglantiAc();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery("SELECT COUNT(*) FROM kullanici")) {
            return sonuc.next() ? sonuc.getInt(1) : 0;
        } catch (SQLException e) {
            throw new VeriTabaniException("Kullanıcı sayısı okunamadı.", e);
        }
    }

    private List<Kullanici> sorgula(String sql, String... parametreler) {
        List<Kullanici> liste = new ArrayList<>();
        try (Connection baglanti = veritabani.baglantiAc();
             PreparedStatement komut = baglanti.prepareStatement(sql)) {
            for (int i = 0; i < parametreler.length; i++) {
                komut.setString(i + 1, parametreler[i]);
            }
            try (ResultSet satirlar = komut.executeQuery()) {
                while (satirlar.next()) {
                    liste.add(satirdanOlustur(satirlar));
                }
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Kullanıcılar okunamadı.", e);
        }
        return liste;
    }

    private Kullanici satirdanOlustur(ResultSet satir) throws SQLException {
        int id = satir.getInt("id");
        String kullaniciAdi = satir.getString("kullanici_adi");
        String sifreHash = satir.getString("sifre_hash");
        String adSoyad = satir.getString("ad_soyad");
        String rol = satir.getString("rol");
        switch (rol) {
            case Yonetici.ROL:
                return new Yonetici(id, kullaniciAdi, sifreHash, adSoyad);
            case Arici.ROL:
                return new Arici(id, kullaniciAdi, sifreHash, adSoyad);
            default:
                throw new SQLException("Bilinmeyen kullanıcı rolü: " + rol);
        }
    }
}
