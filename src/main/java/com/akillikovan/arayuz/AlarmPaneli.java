package com.akillikovan.arayuz;

import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Alarm;
import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Kullanici;
import com.akillikovan.servis.UygulamaBaglami;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class AlarmPaneli extends JPanel {

    private static final int SEVIYE_SUTUNU = 2;

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final Runnable degisiklikBildir;
    private final DefaultTableModel model =
            TabloYardimcisi.model("Zaman", "Kovan", "Seviye", "Tür", "Açıklama", "Durum");
    private final JTable tablo = TabloYardimcisi.tablo(model);
    private final JCheckBox sadeceOkunmamislar = new JCheckBox("Yalnızca okunmamışlar", true);
    private List<Alarm> alarmlar = new ArrayList<>();
    private int okunmamisSayisi;

    public AlarmPaneli(UygulamaBaglami baglam, Kullanici kullanici, Runnable degisiklikBildir) {
        super(new BorderLayout(0, 10));
        this.baglam = baglam;
        this.kullanici = kullanici;
        this.degisiklikBildir = degisiklikBildir;
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton seciliOkundu = Tema.ikincilButon("Seçilenleri Okundu İşaretle");
        JButton tumunuOkundu = Tema.ikincilButon("Tümünü Okundu İşaretle");
        seciliOkundu.addActionListener(olay -> seciliAlarmlariKapat());
        tumunuOkundu.addActionListener(olay -> tumAlarmlariKapat());
        sadeceOkunmamislar.setOpaque(false);
        sadeceOkunmamislar.addActionListener(olay -> yenile());

        JPanel arac = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        arac.setOpaque(false);
        arac.add(sadeceOkunmamislar);
        arac.add(seciliOkundu);
        arac.add(tumunuOkundu);

        tablo.getColumnModel().getColumn(SEVIYE_SUTUNU).setCellRenderer(new SeviyeHucresi());
        TabloYardimcisi.sutunGenislikleri(tablo, 130, 100, 70, 170, 520, 70);

        add(arac, BorderLayout.NORTH);
        add(TabloYardimcisi.kaydirma(tablo), BorderLayout.CENTER);
    }

    public void yenile() {
        try {
            List<Kovan> kovanlar = baglam.getKovanServisi().gorunurKovanlar(kullanici);
            alarmlar = baglam.getIzlemeServisi().gorunurAlarmlar(kovanlar, sadeceOkunmamislar.isSelected());
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
            return;
        }
        model.setRowCount(0);
        okunmamisSayisi = 0;
        for (Alarm alarm : alarmlar) {
            if (!alarm.isOkundu()) {
                okunmamisSayisi++;
            }
            model.addRow(new Object[]{
                Bicim.zaman(alarm.getZaman()),
                alarm.getKovanAdi(),
                alarm.getSeviye(),
                alarm.getTur().getEtiket(),
                alarm.getMesaj(),
                alarm.isOkundu() ? "Okundu" : "Yeni"});
        }
    }

    public int getOkunmamisSayisi() {
        return okunmamisSayisi;
    }

    private void seciliAlarmlariKapat() {
        int[] seciliSatirlar = tablo.getSelectedRows();
        if (seciliSatirlar.length == 0) {
            Mesaj.uyari(this, "Lütfen listeden en az bir alarm seçin.");
            return;
        }
        try {
            for (int satir : seciliSatirlar) {
                Alarm alarm = alarmlar.get(tablo.convertRowIndexToModel(satir));
                if (!alarm.isOkundu()) {
                    baglam.getIzlemeServisi().alarmOkunduIsaretle(alarm);
                }
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
        degisiklikBildir.run();
    }

    private void tumAlarmlariKapat() {
        if (okunmamisSayisi == 0) {
            Mesaj.bilgi(this, "Okunmamış alarm yok.");
            return;
        }
        if (!Mesaj.onayla(this, okunmamisSayisi + " alarmın tümü okundu olarak işaretlensin mi?")) {
            return;
        }
        try {
            for (Alarm alarm : alarmlar) {
                if (!alarm.isOkundu()) {
                    baglam.getIzlemeServisi().alarmOkunduIsaretle(alarm);
                }
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
        degisiklikBildir.run();
    }

    private static final class SeviyeHucresi extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili,
                                                       boolean odakli, int satir, int sutun) {
            super.getTableCellRendererComponent(tablo, deger, secili, odakli, satir, sutun);
            if (deger instanceof AlarmSeviyesi) {
                AlarmSeviyesi seviye = (AlarmSeviyesi) deger;
                setText(seviye.getEtiket());
                setFont(getFont().deriveFont(Font.BOLD));
                if (!secili) {
                    setForeground(Tema.seviyeRengi(seviye));
                }
            }
            return this;
        }
    }
}
