package com.akillikovan.arayuz;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Kullanici;
import com.akillikovan.servis.UygulamaBaglami;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class KullaniciPaneli extends JPanel {

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final DefaultTableModel model = TabloYardimcisi.model("Kullanıcı adı", "Ad soyad", "Rol");
    private final JTextField kullaniciAdiAlani = new JTextField(18);
    private final JTextField adSoyadAlani = new JTextField(18);
    private final JPasswordField sifreAlani = new JPasswordField(18);

    public KullaniciPaneli(UygulamaBaglami baglam, Kullanici kullanici) {
        super(new BorderLayout(16, 0));
        this.baglam = baglam;
        this.kullanici = kullanici;
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(TabloYardimcisi.kaydirma(TabloYardimcisi.tablo(model)), BorderLayout.CENTER);
        add(formOlustur(), BorderLayout.EAST);
        yenile();
    }

    private JPanel formOlustur() {
        JPanel kart = new JPanel(new BorderLayout(0, 12));
        kart.setBackground(Tema.KART);
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.CIZGI),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        kart.setPreferredSize(new Dimension(380, 0));

        JLabel baslik = new JLabel("Yeni arıcı ekle");
        baslik.setFont(Tema.ALT_BASLIK);
        baslik.setForeground(Tema.KAHVE);

        FormPaneli form = new FormPaneli();
        form.satirEkle("Kullanıcı adı", kullaniciAdiAlani);
        form.satirEkle("Ad soyad", adSoyadAlani);
        form.satirEkle("Şifre", sifreAlani);

        JButton ekle = Tema.anaButon("Arıcı Ekle");
        ekle.addActionListener(olay -> ariciEkle());

        JPanel sarmal = new JPanel(new BorderLayout());
        sarmal.setOpaque(false);
        sarmal.add(form, BorderLayout.NORTH);

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(sarmal, BorderLayout.CENTER);
        kart.add(ekle, BorderLayout.SOUTH);
        return kart;
    }

    private void yenile() {
        try {
            model.setRowCount(0);
            for (Kullanici k : baglam.getKullaniciServisi().tumKullanicilar()) {
                model.addRow(new Object[]{k.getKullaniciAdi(), k.getAdSoyad(), k.getRolEtiketi()});
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }

    private void ariciEkle() {
        try {
            Kullanici yeni = baglam.getKullaniciServisi().ariciEkle(kullanici, kullaniciAdiAlani.getText(),
                    adSoyadAlani.getText(), new String(sifreAlani.getPassword()));
            kullaniciAdiAlani.setText("");
            adSoyadAlani.setText("");
            sifreAlani.setText("");
            yenile();
            Mesaj.bilgi(this, yeni.getAdSoyad() + " arıcı olarak eklendi.");
        } catch (GecersizGirisException | YetkisizIslemException e) {
            Mesaj.uyari(this, e.getMessage());
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }
}
