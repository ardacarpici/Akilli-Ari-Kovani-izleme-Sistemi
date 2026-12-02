package com.akillikovan.arayuz;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Bakim;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Kullanici;
import com.akillikovan.model.Olcum;
import com.akillikovan.model.Sensor;
import com.akillikovan.model.SensorTuru;
import com.akillikovan.servis.KuralMotoru;
import com.akillikovan.servis.UygulamaBaglami;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class KovanDetayDialog extends TemelDiyalog {

    private static final int GOSTERILECEK_OLCUM = 72;

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final Kovan kovan;
    private final JComboBox<SensorTuru> sensorKutusu = new JComboBox<>(SensorTuru.values());
    private final GrafikPaneli grafik = new GrafikPaneli();
    private final DefaultTableModel olcumModeli = TabloYardimcisi.model("Zaman", "Değer", "Saatlik değişim");
    private final DefaultTableModel bakimModeli =
            TabloYardimcisi.model("Tarih", "Yapan", "Çerçeve", "Ana arı", "Açıklama");

    private KovanDetayDialog(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan kovan) {
        super(sahip, kovan.getAd() + " - Ayrıntılar");
        this.baglam = baglam;
        this.kullanici = kullanici;
        this.kovan = kovan;

        JPanel govde = new JPanel(new BorderLayout(0, 12));
        govde.setOpaque(false);
        govde.add(ozetOlustur(), BorderLayout.NORTH);
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Grafik", grafikSekmesi());
        sekmeler.addTab("Ölçüm Geçmişi", TabloYardimcisi.kaydirma(TabloYardimcisi.tablo(olcumModeli)));
        sekmeler.addTab("Bakım Kayıtları", bakimSekmesi());
        govde.add(sekmeler, BorderLayout.CENTER);
        govde.setPreferredSize(new Dimension(860, 540));

        sensorKutusu.addActionListener(olay -> olcumleriYukle());
        olcumleriYukle();
        bakimlariYukle();

        JButton kapat = Tema.anaButon("Kapat");
        kapat.addActionListener(olay -> dispose());
        icerikYerlestir(kovan.getAd(), govde, kapat);
    }

    public static void ac(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan kovan) {
        new KovanDetayDialog(sahip, baglam, kullanici, kovan).setVisible(true);
    }

    private JPanel ozetOlustur() {
        JPanel ozet = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        ozet.setOpaque(false);
        ozet.add(Tema.rozet(kovan.getDurum().getEtiket(), Tema.durumRengi(kovan.getDurum())));
        ozet.add(bilgiEtiketi("Konum", kovan.getKonum()));
        ozet.add(bilgiEtiketi("Arıcı", kovan.getAriciAdi()));
        ozet.add(bilgiEtiketi("Kurulum", Bicim.tarih(kovan.getKurulumTarihi())));
        ozet.add(bilgiEtiketi("Mevsim", baglam.getIzlemeServisi().getAktifMevsim().getEtiket()));
        return ozet;
    }

    private JLabel bilgiEtiketi(String baslik, String deger) {
        JLabel etiket = new JLabel(baslik + ": " + deger);
        etiket.setForeground(Tema.SOLUK_YAZI);
        return etiket;
    }

    private JPanel grafikSekmesi() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ust.setOpaque(false);
        ust.add(new JLabel("Sensör:"));
        ust.add(sensorKutusu);
        panel.add(ust, BorderLayout.NORTH);
        panel.add(grafik, BorderLayout.CENTER);
        return panel;
    }

    private JPanel bakimSekmesi() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton bakimEkle = Tema.ikincilButon("Bakım Ekle");
        bakimEkle.addActionListener(olay -> {
            if (BakimFormu.ac(this, baglam, kullanici, kovan)) {
                bakimlariYukle();
            }
        });
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ust.setOpaque(false);
        ust.add(bakimEkle);
        JTable tablo = TabloYardimcisi.tablo(bakimModeli);
        TabloYardimcisi.sutunGenislikleri(tablo, 90, 130, 70, 70, 400);
        panel.add(ust, BorderLayout.NORTH);
        panel.add(TabloYardimcisi.kaydirma(tablo), BorderLayout.CENTER);
        return panel;
    }

    private void olcumleriYukle() {
        SensorTuru tur = (SensorTuru) sensorKutusu.getSelectedItem();
        Sensor sensor = kovan.sensorBul(tur);
        if (sensor == null) {
            return;
        }
        try {
            List<Olcum> olcumler = baglam.getIzlemeServisi().sonOlcumler(sensor, GOSTERILECEK_OLCUM);
            grafik.veriAyarla(tur, olcumler, esikler(tur));
            olcumModeli.setRowCount(0);
            for (int i = olcumler.size() - 1; i >= 0; i--) {
                Olcum olcum = olcumler.get(i);
                String degisim = (i > 0) ? Bicim.degisim(olcum.getDeger() - olcumler.get(i - 1).getDeger()) : "-";
                olcumModeli.addRow(new Object[]{
                    Bicim.zaman(olcum.getZaman()), Bicim.deger(tur, olcum.getDeger()), degisim});
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }

    private void bakimlariYukle() {
        try {
            bakimModeli.setRowCount(0);
            for (Bakim bakim : baglam.getKovanServisi().bakimlar(kovan.getId())) {
                bakimModeli.addRow(new Object[]{
                    Bicim.tarih(bakim.getTarih()),
                    bakim.getKullaniciAdSoyad(),
                    bakim.getCerceveSayisi(),
                    bakim.isAnaAriGoruldu() ? "Görüldü" : "Görülmedi",
                    bakim.getAciklama()});
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }

    private static double[] esikler(SensorTuru tur) {
        return switch (tur) {
            case SICAKLIK -> new double[]{KuralMotoru.UST_SICAKLIK, KuralMotoru.KRITIK_SICAKLIK};
            case NEM -> new double[]{KuralMotoru.UST_NEM};
            case AGIRLIK -> new double[0];
        };
    }
}
