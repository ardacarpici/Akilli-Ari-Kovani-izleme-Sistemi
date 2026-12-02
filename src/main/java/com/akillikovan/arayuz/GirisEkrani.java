package com.akillikovan.arayuz;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.model.Kullanici;
import com.akillikovan.servis.UygulamaBaglami;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class GirisEkrani extends JFrame {

    private final UygulamaBaglami baglam;
    private final JTextField kullaniciAdiAlani = new JTextField(20);
    private final JPasswordField sifreAlani = new JPasswordField(20);

    public GirisEkrani(UygulamaBaglami baglam) {
        super("Akıllı Arı Kovanı - Giriş");
        this.baglam = baglam;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(icerikOlustur());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel icerikOlustur() {
        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Tema.ARKA_PLAN);

        JPanel ust = new JPanel(new GridLayout(2, 1));
        ust.setBackground(Tema.KAHVE);
        ust.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        JLabel baslik = new JLabel("Akıllı Arı Kovanı", Tema.logo(40), SwingConstants.LEFT);
        baslik.setIconTextGap(12);
        baslik.setFont(Tema.BASLIK);
        baslik.setForeground(Color.WHITE);
        JLabel altBaslik = new JLabel("Sensör tabanlı kovan izleme ve uyarı sistemi");
        altBaslik.setFont(Tema.KUCUK);
        altBaslik.setForeground(Tema.BAL_ACIK);
        altBaslik.setBorder(BorderFactory.createEmptyBorder(6, 52, 0, 0));
        ust.add(baslik);
        ust.add(altBaslik);
        kok.add(ust, BorderLayout.NORTH);

        FormPaneli form = new FormPaneli();
        form.setBorder(BorderFactory.createEmptyBorder(22, 28, 8, 28));
        form.satirEkle("Kullanıcı adı", kullaniciAdiAlani);
        form.satirEkle("Şifre", sifreAlani);
        kok.add(form, BorderLayout.CENTER);

        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setOpaque(false);
        alt.setBorder(BorderFactory.createEmptyBorder(4, 28, 22, 28));
        JButton girisButonu = Tema.anaButon("Giriş Yap");
        girisButonu.addActionListener(olay -> girisYap());
        JLabel ipucu = new JLabel("Deneme hesapları: admin / admin123  ·  ahmet / arici123", SwingConstants.CENTER);
        ipucu.setFont(Tema.KUCUK);
        ipucu.setForeground(Tema.SOLUK_YAZI);
        alt.add(girisButonu, BorderLayout.NORTH);
        alt.add(ipucu, BorderLayout.SOUTH);
        kok.add(alt, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(girisButonu);
        return kok;
    }

    private void girisYap() {
        try {
            Kullanici kullanici = baglam.getKullaniciServisi()
                    .girisYap(kullaniciAdiAlani.getText(), new String(sifreAlani.getPassword()));
            new AnaPencere(baglam, kullanici).setVisible(true);
            dispose();
        } catch (GecersizGirisException e) {
            Mesaj.uyari(this, e.getMessage());
            sifreAlani.setText("");
            sifreAlani.requestFocusInWindow();
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }
}
