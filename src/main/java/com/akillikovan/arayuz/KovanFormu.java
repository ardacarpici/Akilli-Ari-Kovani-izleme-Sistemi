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
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class KovanFormu extends TemelDiyalog {

    private final UygulamaBaglami baglam;
    private final Kullanici kullanici;
    private final Kovan duzenlenen;
    private final JTextField adAlani = new JTextField(24);
    private final JTextField konumAlani = new JTextField(24);
    private final JComboBox<Kullanici> ariciKutusu = new JComboBox<>();
    private final JTextField kurulumAlani = new JTextField(24);
    private final JTextField agirlikAlani = new JTextField(24);
    private boolean kaydedildi;

    private KovanFormu(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan duzenlenen) {
        super(sahip, duzenlenen == null ? "Yeni Kovan" : "Kovanı Düzenle");
        this.baglam = baglam;
        this.kullanici = kullanici;
        this.duzenlenen = duzenlenen;

        aricileriDoldur();
        alanlariDoldur();

        FormPaneli form = new FormPaneli();
        form.satirEkle("Kovan adı", adAlani);
        form.satirEkle("Konum", konumAlani);
        form.satirEkle("Arıcı", ariciKutusu);
        form.satirEkle("Kurulum tarihi", kurulumAlani);
        form.satirEkle("Başlangıç ağırlığı (kg)", agirlikAlani);

        JButton kaydet = Tema.anaButon("Kaydet");
        JButton iptal = Tema.ikincilButon("İptal");
        kaydet.addActionListener(olay -> kaydet());
        iptal.addActionListener(olay -> dispose());
        icerikYerlestir(duzenlenen == null ? "Yeni kovan ekle" : duzenlenen.getAd() + " kovanını düzenle",
                form, kaydet, iptal);
    }

    public static boolean ac(Window sahip, UygulamaBaglami baglam, Kullanici kullanici, Kovan duzenlenen) {
        KovanFormu form = new KovanFormu(sahip, baglam, kullanici, duzenlenen);
        form.setVisible(true);
        return form.kaydedildi;
    }

    private void aricileriDoldur() {
        if (!kullanici.kullaniciYonetebilirMi()) {
            ariciKutusu.addItem(kullanici);
            ariciKutusu.setEnabled(false);
            return;
        }
        try {
            for (Kullanici arici : baglam.getKullaniciServisi().aricilar()) {
                ariciKutusu.addItem(arici);
            }
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }

    private void alanlariDoldur() {
        LocalDate simulasyonTarihi = baglam.getIzlemeServisi().getSimulasyonZamani().toLocalDate();
        if (duzenlenen == null) {
            kurulumAlani.setText(simulasyonTarihi.format(Dogrulayici.TARIH_BICIMI));
            return;
        }
        adAlani.setText(duzenlenen.getAd());
        konumAlani.setText(duzenlenen.getKonum());
        kurulumAlani.setText(duzenlenen.getKurulumTarihi().format(Dogrulayici.TARIH_BICIMI));
        kurulumAlani.setEnabled(false);
        agirlikAlani.setText("Sensörden okunuyor");
        agirlikAlani.setEnabled(false);
        for (int i = 0; i < ariciKutusu.getItemCount(); i++) {
            if (ariciKutusu.getItemAt(i).getId() == duzenlenen.getAriciId()) {
                ariciKutusu.setSelectedIndex(i);
                break;
            }
        }
    }

    private void kaydet() {
        KovanServisi kovanServisi = baglam.getKovanServisi();
        Kullanici seciliArici = (Kullanici) ariciKutusu.getSelectedItem();
        int ariciId = (seciliArici == null) ? 0 : seciliArici.getId();
        try {
            if (duzenlenen == null) {
                LocalDate enGecTarih = baglam.getIzlemeServisi().getSimulasyonZamani().toLocalDate();
                LocalDate kurulum = Dogrulayici.tarih(kurulumAlani.getText(), "Kurulum tarihi", enGecTarih);
                double agirlik = Dogrulayici.ondalikSayi(agirlikAlani.getText(), "Başlangıç ağırlığı",
                        KovanServisi.MIN_AGIRLIK, KovanServisi.MAX_AGIRLIK);
                Kovan yeniKovan = new Kovan(adAlani.getText(), konumAlani.getText(), ariciId, kurulum);
                kovanServisi.kovanEkle(kullanici, yeniKovan, agirlik, baglam.getIzlemeServisi().getSimulasyonZamani());
            } else {
                Kovan guncelKovan = new Kovan(duzenlenen.getId(), adAlani.getText(), konumAlani.getText(), ariciId,
                        duzenlenen.getKurulumTarihi(), duzenlenen.getDurum());
                kovanServisi.kovanGuncelle(kullanici, guncelKovan);
            }
            kaydedildi = true;
            dispose();
        } catch (GecersizGirisException | YetkisizIslemException | KovanBulunamadiException e) {
            Mesaj.uyari(this, e.getMessage());
        } catch (VeriTabaniException e) {
            Mesaj.hata(this, e);
        }
    }
}
