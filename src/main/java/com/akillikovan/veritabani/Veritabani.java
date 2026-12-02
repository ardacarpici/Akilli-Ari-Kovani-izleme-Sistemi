package com.akillikovan.veritabani;

import com.akillikovan.istisna.VeriTabaniException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Veritabani {

    private static final DateTimeFormatter ZAMAN_BICIMI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String[] TABLOLAR = {
        """
        CREATE TABLE IF NOT EXISTS kullanici (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            kullanici_adi TEXT NOT NULL UNIQUE,
            sifre_hash TEXT NOT NULL,
            ad_soyad TEXT NOT NULL,
            rol TEXT NOT NULL CHECK (rol IN ('ARICI', 'YONETICI'))
        )""",
        """
        CREATE TABLE IF NOT EXISTS kovan (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            ad TEXT NOT NULL,
            konum TEXT NOT NULL,
            arici_id INTEGER NOT NULL REFERENCES kullanici(id),
            kurulum_tarihi TEXT NOT NULL,
            durum TEXT NOT NULL DEFAULT 'NORMAL'
        )""",
        """
        CREATE TABLE IF NOT EXISTS sensor (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            kovan_id INTEGER NOT NULL REFERENCES kovan(id) ON DELETE CASCADE,
            tur TEXT NOT NULL,
            UNIQUE (kovan_id, tur)
        )""",
        """
        CREATE TABLE IF NOT EXISTS olcum (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            sensor_id INTEGER NOT NULL REFERENCES sensor(id) ON DELETE CASCADE,
            deger REAL NOT NULL,
            zaman TEXT NOT NULL
        )""",
        "CREATE INDEX IF NOT EXISTS idx_olcum_sensor_zaman ON olcum(sensor_id, zaman)",
        """
        CREATE TABLE IF NOT EXISTS alarm (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            kovan_id INTEGER NOT NULL REFERENCES kovan(id) ON DELETE CASCADE,
            tur TEXT NOT NULL,
            seviye TEXT NOT NULL,
            mesaj TEXT NOT NULL,
            zaman TEXT NOT NULL,
            okundu INTEGER NOT NULL DEFAULT 0
        )""",
        """
        CREATE TABLE IF NOT EXISTS bakim (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            kovan_id INTEGER NOT NULL REFERENCES kovan(id) ON DELETE CASCADE,
            kullanici_id INTEGER NOT NULL REFERENCES kullanici(id),
            tarih TEXT NOT NULL,
            cerceve_sayisi INTEGER NOT NULL,
            ana_ari_goruldu INTEGER NOT NULL,
            aciklama TEXT
        )"""
    };

    private final String baglantiAdresi;

    public Veritabani(String dosyaYolu) {
        this.baglantiAdresi = "jdbc:sqlite:" + dosyaYolu;
    }

    public Connection baglantiAc() throws SQLException {
        Connection baglanti = DriverManager.getConnection(baglantiAdresi);
        try (Statement komut = baglanti.createStatement()) {
            komut.execute("PRAGMA foreign_keys = ON");
        }
        return baglanti;
    }

    public void tablolariOlustur() {
        try (Connection baglanti = baglantiAc(); Statement komut = baglanti.createStatement()) {
            for (String sql : TABLOLAR) {
                komut.execute(sql);
            }
        } catch (SQLException e) {
            throw new VeriTabaniException("Veritabanı tabloları oluşturulamadı.", e);
        }
    }

    static int uretilenId(PreparedStatement komut) throws SQLException {
        try (ResultSet anahtarlar = komut.getGeneratedKeys()) {
            if (anahtarlar.next()) {
                return anahtarlar.getInt(1);
            }
        }
        throw new SQLException("Eklenen kaydın numarası alınamadı.");
    }

    static String zamanYaz(LocalDateTime zaman) {
        return zaman.format(ZAMAN_BICIMI);
    }

    static LocalDateTime zamanOku(String metin) {
        return LocalDateTime.parse(metin, ZAMAN_BICIMI);
    }

    static String tarihYaz(LocalDate tarih) {
        return tarih.toString();
    }

    static LocalDate tarihOku(String metin) {
        return LocalDate.parse(metin);
    }
}
