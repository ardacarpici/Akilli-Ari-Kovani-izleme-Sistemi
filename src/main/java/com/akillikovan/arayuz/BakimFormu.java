package com.akillikovan.arayuz;

import com.akillikovan.istisna.GecersizGirisException;
import com.akillikovan.istisna.KovanBulunamadiException;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.istisna.YetkisizIslemException;
import com.akillikovan.model.Kovan;
import com.akillikovan.model.Kullanici;
import com.akillikovan.servis.Dogrulayici;
import com.akillikovan.servis.KovanServisi;
import com.akillikovan.servis.UygulamaBaglami;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class BakimFormu extends TemelDiyalog {

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final Kovan kovan;
    private final JTextField tarihAlani = new JTextField(24);
    private final JTextField cerceveAlani = new JTextField(24);
    private final JCheckBox anaAriKutusu = new JCheckBox("Ana arı görüldü");
    private final JTextArea aciklamaAlani = new JTextArea(4, 24);
    private boolean kaydedildi;

    private BakimFormu(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan kovan) {
        super(sahip, "Bakım Kaydı");
        this.baglam = baglam;
        this.kullanici = kullanici;
        this.kovan = kovan;

        LocalDate simulasyonTarihi = baglam.getIzlemeServisi().getSimulasyonZamani().toLocalDate();
        tarihAlani.setText(simulasyonTarihi.format(Dogrulayici.TARIH_BICIMI));
        anaAriKutusu.setOpaque(false);
        aciklamaAlani.setLineWrap(true);
        aciklamaAlani.setWrapStyleWord(true);

        FormPaneli form = new FormPaneli();
        form.satirEkle("Bakım tarihi", tarihAlani);
        form.satirEkle("Çerçeve sayısı", cerceveAlani);
        form.satirEkle("Ana arı", anaAriKutusu);
        form.satirEkle("Açıklama", new JScrollPane(aciklamaAlani));

        JButton kaydet = Tema.anaButon("Kaydet");
        JButton iptal = Tema.ikincilButon("İptal");
        kaydet.addActionListener(olay -> kaydet());
        iptal.addActionListener(olay -> dispose());
        icerikYerlestir(kovan.getAd() + " için bakım kaydı", form, kaydet, iptal);
    }

    public static boolean ac(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan kovan) {
        BakimFormu form = new BakimFormu(sahip, baglam, kullanici, kovan);
        form.setVisible(true);
        return form.kaydedildi;
    }

    private void kaydet() {
        try {
            LocalDate enGecTarih = baglam.getIzlemeServisi().getSimulasyonZamani().toLocalDate();
            LocalDate tarih = Dogrulayici.tarih(tarihAlani.getText(), "Bakım tarihi", enGecTarih);
            int cerceveSayisi = Dogrulayici.tamSayi(cerceveAlani.getText(), "Çerçeve sayısı", 0,
                    KovanServisi.MAX_CERCEVE);
            baglam.getKovanServisi().bakimEkle(kullanici, kovan.getId(), tarih, cerceveSayisi,
                    anaAriKutusu.isSelected(), aciklamaAlani.getText());
            baglam.getIzlemeServisi().bakimYapildi(kovan.getId());
            kaydedildi = true;
            dispose();
        } catch (GecersizGirisException | YetkisizIslemException | KovanBulunamadiException e) {
            Mesaj.uyari(this, e.getMessage());
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }
}
