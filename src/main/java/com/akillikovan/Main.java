package com.akillikovan;

import com.akillikovan.arayuz.GirisEkrani;
import com.akillikovan.arayuz.Mesaj;
import com.akillikovan.arayuz.Tema;
import com.akillikovan.istisna.VeriTabaniException;
import com.akillikovan.servis.UygulamaBaglami;
import javax.swing.SwingUtilities;

public class Main {

    private static final String VERITABANI_DOSYASI = "akilli_kovan.db";

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((is, hata) ->
                SwingUtilities.invokeLater(() -> Mesaj.beklenmeyenHata(hata)));

        SwingUtilities.invokeLater(() -> {
            Tema.uygula();
            try {
                UygulamaBaglami baglam = new UygulamaBaglami(VERITABANI_DOSYASI, true);
                new GirisEkrani(baglam).setVisible(true);
            } catch (VeriTabaniException e) {
                Mesaj.hata(null, e);
                System.exit(1);
            }
        });
    }
}
