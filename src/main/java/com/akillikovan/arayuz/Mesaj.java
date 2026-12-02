package com.akillikovan.arayuz;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class Mesaj {

    private Mesaj() {
    }

    public static void bilgi(Component sahip, String mesaj) {
        JOptionPane.showMessageDialog(sahip, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void uyari(Component sahip, String mesaj) {
        JOptionPane.showMessageDialog(sahip, mesaj, "Geçersiz İşlem", JOptionPane.WARNING_MESSAGE);
    }

    public static void hata(Component sahip, Exception hata) {
        String ayrinti = (hata.getCause() != null) ? "\n\nAyrıntı: " + hata.getCause().getMessage() : "";
        JOptionPane.showMessageDialog(sahip, hata.getMessage() + ayrinti, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean onayla(Component sahip, String soru) {
        int cevap = JOptionPane.showConfirmDialog(sahip, soru, "Onay", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return cevap == JOptionPane.YES_OPTION;
    }

    public static void beklenmeyenHata(Throwable hata) {
        hata.printStackTrace();
        JOptionPane.showMessageDialog(null,
                "Beklenmeyen bir hata oluştu ve işlem tamamlanamadı.\nUygulama çalışmaya devam ediyor.\n\n" + hata,
                "Beklenmeyen Hata", JOptionPane.ERROR_MESSAGE);
    }
}
