package com.akillikovan.arayuz;

import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Kullanici;
import com.akillikovan.model.Mevsim;
import com.akillikovan.servis.IzlemeServisi;
import com.akillikovan.servis.TurSonucu;
import com.akillikovan.servis.UygulamaBaglami;
import com.akillikovan.servis.Zamanlayici;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class AnaPencere extends JFrame implements KovanKarti.Eylemler {

    private static final String[] HIZ_SECENEKLERI = {"1 sn = 1 saat", "3 sn = 1 saat", "10 sn = 1 saat", "Gerçek zaman"};
    private static final int[] HIZ_SANIYELERI = {1, 3, 10, 3600};
    private static final String TAKVIME_GORE = "Takvime göre";
    private static final int ALARM_SEKMESI = 1;

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final IzlemeServisi izlemeServisi;
    private final Zamanlayici zamanlayici;
    private final AlarmPaneli alarmPaneli;
    private final JPanel kartPaneli = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JTabbedPane sekmeler = new JTabbedPane();
    private final JButton baslatButonu = Tema.anaButon("Simülasyonu Başlat");
    private final JLabel saatEtiketi = new JLabel();
    private final JLabel mevsimEtiketi = new JLabel();
    private final JLabel durumCubugu = new JLabel(" ");

    public AnaPencere(UygulamaBaglami baglam, Kullanici kullanici) {
        super("Akıllı Arı Kovanı İzleme Sistemi");
        this.baglam = baglam;
        this.kullanici = kullanici;
        this.izlemeServisi = baglam.getIzlemeServisi();
        this.zamanlayici = new Zamanlayici(izlemeServisi, HIZ_SANIYELERI[0], this::turTamamlandi, this::zamanlayiciHatasi);
        this.alarmPaneli = new AlarmPaneli(baglam, kullanici, this::yenile);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));

        JPanel ust = new JPanel(new BorderLayout());
        ust.add(baslikCubugu(), BorderLayout.NORTH);
        ust.add(simulasyonCubugu(), BorderLayout.SOUTH);

        sekmeler.addTab("Kovanlar", kovanlarSekmesi());
        sekmeler.addTab("Alarmlar", alarmPaneli);
        if (kullanici.kullaniciYonetebilirMi()) {
            sekmeler.addTab("Kullanıcılar", new KullaniciPaneli(baglam, kullanici));
        }

        durumCubugu.setFont(Tema.KUCUK);
        durumCubugu.setForeground(Tema.SOLUK_YAZI);
        durumCubugu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.CIZGI),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));

        JPanel kok = new JPanel(new BorderLayout());
        kok.add(ust, BorderLayout.NORTH);
        kok.add(sekmeler, BorderLayout.CENTER);
        kok.add(durumCubugu, BorderLayout.SOUTH);
        setContentPane(kok);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        yenile();
    }

    private JPanel baslikCubugu() {
        JPanel baslik = new JPanel(new BorderLayout());
        baslik.setBackground(Tema.KAHVE);
        baslik.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel uygulamaAdi = new JLabel("Akıllı Arı Kovanı İzleme Sistemi", Tema.logo(34), SwingConstants.LEFT);
        uygulamaAdi.setIconTextGap(12);
        uygulamaAdi.setFont(Tema.BASLIK);
        uygulamaAdi.setForeground(Color.WHITE);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sag.setOpaque(false);
        JLabel kullaniciEtiketi = new JLabel(kullanici.getAdSoyad() + "  ·  " + kullanici.getRolEtiketi());
        kullaniciEtiketi.setForeground(Tema.BAL_ACIK);
        JButton cikis = Tema.ikincilButon("Çıkış Yap");
        cikis.addActionListener(olay -> cikisYap());
        sag.add(kullaniciEtiketi);
        sag.add(cikis);

        baslik.add(uygulamaAdi, BorderLayout.WEST);
        baslik.add(sag, BorderLayout.EAST);
        return baslik;
    }

    private JPanel simulasyonCubugu() {
        JPanel cubuk = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        cubuk.setBackground(Tema.BAL_ACIK);
        cubuk.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.CIZGI));

        baslatButonu.addActionListener(olay -> simulasyonuBaslatDurdur());
        JButton ilerlet = Tema.ikincilButon("1 Saat İlerlet");
        ilerlet.addActionListener(olay -> zamanlayici.tetikle());

        JComboBox<String> hizKutusu = new JComboBox<>(HIZ_SECENEKLERI);
        hizKutusu.addActionListener(olay -> zamanlayici.setSaatBasinaSaniye(HIZ_SANIYELERI[hizKutusu.getSelectedIndex()]));

        JComboBox<Object> mevsimKutusu = new JComboBox<>();
        mevsimKutusu.addItem(TAKVIME_GORE);
        for (Mevsim mevsim : Mevsim.values()) {
            mevsimKutusu.addItem(mevsim);
        }
        mevsimKutusu.addActionListener(olay -> {
            Object secim = mevsimKutusu.getSelectedItem();
            if (secim instanceof Mevsim) {
                izlemeServisi.setSecilenMevsim((Mevsim) secim);
            } else {
                izlemeServisi.setSecilenMevsim(null);
            }
            simulasyonBilgisiniGuncelle();
        });

        saatEtiketi.setFont(Tema.KALIN);
        saatEtiketi.setForeground(Tema.KAHVE);
        mevsimEtiketi.setForeground(Tema.KAHVE);

        cubuk.add(baslatButonu);
        cubuk.add(ilerlet);
        cubuk.add(ayirac());
        cubuk.add(new JLabel("Hız:"));
        cubuk.add(hizKutusu);
        cubuk.add(new JLabel("Mevsim:"));
        cubuk.add(mevsimKutusu);
        cubuk.add(ayirac());
        cubuk.add(saatEtiketi);
        cubuk.add(mevsimEtiketi);
        return cubuk;
    }

    private JSeparator ayirac() {
        JSeparator ayirac = new JSeparator(SwingConstants.VERTICAL);
        ayirac.setPreferredSize(new Dimension(1, 24));
        return ayirac;
    }

    private JPanel kovanlarSekmesi() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Tema.ARKA_PLAN);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel arac = new JPanel(new BorderLayout());
        arac.setOpaque(false);
        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);
        JButton yeniKovan = Tema.anaButon("+ Yeni Kovan");
        JButton yenileButonu = Tema.ikincilButon("Yenile");
        yeniKovan.addActionListener(olay -> yeniKovanEkle());
        yenileButonu.addActionListener(olay -> yenile());
        sol.add(yeniKovan);
        sol.add(yenileButonu);
        JPanel aciklama = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aciklama.setOpaque(false);
        aciklama.add(Tema.rozet("Normal", Tema.YESIL));
        aciklama.add(Tema.rozet("Uyarı", Tema.TURUNCU));
        aciklama.add(Tema.rozet("Kritik", Tema.KIRMIZI));
        arac.add(sol, BorderLayout.WEST);
        arac.add(aciklama, BorderLayout.EAST);

        kartPaneli.setOpaque(false);
        JPanel sarmal = new JPanel(new BorderLayout());
        sarmal.setOpaque(false);
        sarmal.add(kartPaneli, BorderLayout.NORTH);
        JScrollPane kaydirma = new JScrollPane(sarmal);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Tema.ARKA_PLAN);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(arac, BorderLayout.NORTH);
        panel.add(kaydirma, BorderLayout.CENTER);
        return panel;
    }

    public void yenile() {
        List<Kovan> kovanlar;
        try {
            kovanlar = baglam.getKovanServisi().gorunurKovanlar(kullanici);
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
            return;
        }
        kartPaneli.removeAll();
        if (kovanlar.isEmpty()) {
            JLabel bos = new JLabel("Henüz kovan yok. \"+ Yeni Kovan\" ile ilk kovanınızı ekleyin.");
            bos.setForeground(Tema.SOLUK_YAZI);
            kartPaneli.add(bos);
        }
        for (Kovan kovan : kovanlar) {
            kartPaneli.add(new KovanKarti(kovan, this));
        }
        kartPaneli.revalidate();
        kartPaneli.repaint();

        alarmPaneli.yenile();
        int okunmamis = alarmPaneli.getOkunmamisSayisi();
        sekmeler.setTitleAt(ALARM_SEKMESI, okunmamis > 0 ? "Alarmlar (" + okunmamis + ")" : "Alarmlar");
        simulasyonBilgisiniGuncelle();
    }

    private void simulasyonBilgisiniGuncelle() {
        saatEtiketi.setText("Simülasyon saati: " + Bicim.zaman(izlemeServisi.getSimulasyonZamani()));
        mevsimEtiketi.setText("Aktif mevsim: " + izlemeServisi.getAktifMevsim().getEtiket());
    }

    private void simulasyonuBaslatDurdur() {
        if (zamanlayici.calisiyorMu()) {
            zamanlayici.durdur();
            baslatButonu.setText("Simülasyonu Başlat");
            durumCubugu.setText("Simülasyon durduruldu.");
        } else {
            zamanlayici.baslat();
            baslatButonu.setText("Simülasyonu Durdur");
            durumCubugu.setText("Simülasyon çalışıyor: sensörler her simülasyon saatinde okunuyor.");
        }
    }

    private void turTamamlandi(TurSonucu sonuc) {
        yenile();
        durumCubugu.setText(String.format("%s ölçüm turu tamamlandı  ·  %d sensör okundu  ·  %d arızalı  ·  %d yeni alarm",
                Bicim.zaman(sonuc.getZaman()), sonuc.getOkunanSensor(), sonuc.getArizaliSensor(), sonuc.getYeniAlarm()));
        if (sonuc.getYeniAlarm() > 0) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void zamanlayiciHatasi(Exception hata) {
        baslatButonu.setText("Simülasyonu Başlat");
        durumCubugu.setText("Simülasyon bir hata nedeniyle durduruldu.");
        Mesaj.hata(this, hata);
    }

    private void yeniKovanEkle() {
        if (KovanFormu.ac(this, baglam, kullanici, null)) {
            yenile();
            durumCubugu.setText("Yeni kovan eklendi.");
        }
    }

    private void cikisYap() {
        if (!Mesaj.onayla(this, "Oturumu kapatmak istiyor musunuz?")) {
            return;
        }
        zamanlayici.durdur();
        dispose();
        new GirisEkrani(baglam).setVisible(true);
    }

    @Override
    public void detayGoster(Kovan kovan) {
        KovanDetayDialog.ac(this, baglam, kullanici, kovan);
        yenile();
    }

    @Override
    public void bakimEkle(Kovan kovan) {
        if (BakimFormu.ac(this, baglam, kullanici, kovan)) {
            yenile();
            durumCubugu.setText(kovan.getAd() + " için bakım kaydı eklendi.");
        }
    }

    @Override
    public void duzenle(Kovan kovan) {
        if (KovanFormu.ac(this, baglam, kullanici, kovan)) {
            yenile();
        }
    }

    @Override
    public void sil(Kovan kovan) {
        if (!Mesaj.onayla(this, kovan.getAd() + " kovanı ve tüm ölçüm, alarm ve bakım kayıtları silinecek. Emin misiniz?")) {
            return;
        }
        try {
            baglam.getKovanServisi().kovanSil(kullanici, kovan.getId());
            durumCubugu.setText(kovan.getAd() + " silindi.");
        } catch (KovanBulunamadiException | YetkisizIslemException e) {
            Mesaj.uyari(this, e.getMessage());
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
        yenile();
    }
}
