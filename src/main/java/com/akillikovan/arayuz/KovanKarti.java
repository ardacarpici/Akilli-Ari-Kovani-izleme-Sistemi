package com.akillikovan.arayuz;

import com.akillikovan.model.Kovan;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.SensorTuru;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class KovanKarti extends JPanel {

    public interface Eylemler {
        void detayGoster(Kovan kovan);

        void bakimEkle(Kovan kovan);

        void duzenle(Kovan kovan);

        void sil(Kovan kovan);
    }

    public KovanKarti(Kovan kovan, Eylemler eylemler) {
        super(new BorderLayout(0, 12));
        Color durumRengi = Tema.durumRengi(kovan.getDurum());
        setBackground(Tema.KART);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.CIZGI),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(5, 0, 0, 0, durumRengi),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));

        add(baslikOlustur(kovan, durumRengi), BorderLayout.NORTH);
        add(degerlerOlustur(kovan), BorderLayout.CENTER);
        add(butonlarOlustur(kovan, eylemler), BorderLayout.SOUTH);
    }

    private JPanel baslikOlustur(Kovan kovan, Color durumRengi) {
        JPanel baslik = new JPanel(new BorderLayout(8, 0));
        baslik.setOpaque(false);
        JPanel metinler = new JPanel(new GridLayout(2, 1, 0, 2));
        metinler.setOpaque(false);
        JLabel ad = new JLabel(kovan.getAd());
        ad.setFont(Tema.ALT_BASLIK);
        ad.setForeground(Tema.KAHVE);
        JLabel ayrinti = new JLabel(kovan.getKonum() + "  ·  " + kovan.getAriciAdi());
        ayrinti.setFont(Tema.KUCUK);
        ayrinti.setForeground(Tema.SOLUK_YAZI);
        metinler.add(ad);
        metinler.add(ayrinti);
        baslik.add(metinler, BorderLayout.CENTER);

        JPanel rozetKutusu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rozetKutusu.setOpaque(false);
        rozetKutusu.add(Tema.rozet(kovan.getDurum().getEtiket(), durumRengi));
        baslik.add(rozetKutusu, BorderLayout.EAST);
        return baslik;
    }

    private JPanel degerlerOlustur(Kovan kovan) {
        JPanel degerler = new JPanel(new GridLayout(SensorTuru.values().length, 2, 4, 6));
        degerler.setOpaque(false);
        for (SensorTuru tur : SensorTuru.values()) {
            Sensor sensor = kovan.sensorBul(tur);
            JLabel etiket = new JLabel(tur.getEtiket());
            etiket.setForeground(Tema.SOLUK_YAZI);
            JLabel deger = new JLabel(sensor != null ? Bicim.deger(tur, sensor.getSonDeger()) : "-",
                    SwingConstants.RIGHT);
            deger.setFont(Tema.BUYUK_DEGER);
            deger.setForeground(Tema.KAHVE);
            degerler.add(etiket);
            degerler.add(deger);
        }
        return degerler;
    }

    private JPanel butonlarOlustur(Kovan kovan, Eylemler eylemler) {
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        butonlar.setOpaque(false);
        JButton detay = Tema.kucukButon("Detay");
        JButton bakim = Tema.kucukButon("Bakım Ekle");
        JButton duzenle = Tema.kucukButon("Düzenle");
        JButton sil = Tema.tehlikeButonu("Sil");
        detay.addActionListener(olay -> eylemler.detayGoster(kovan));
        bakim.addActionListener(olay -> eylemler.bakimEkle(kovan));
        duzenle.addActionListener(olay -> eylemler.duzenle(kovan));
        sil.addActionListener(olay -> eylemler.sil(kovan));
        butonlar.add(detay);
        butonlar.add(bakim);
        butonlar.add(duzenle);
        butonlar.add(sil);
        return butonlar;
    }
}
