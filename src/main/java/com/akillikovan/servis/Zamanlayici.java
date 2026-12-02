package com.akillikovan.servis;

import com.akillikovan.istisna.VeriTabaniException;
import java.util.function.Consumer;
import javax.swing.Timer;

public final class Zamanlayici {

    private final IzlemeServisi izlemeServisi;
    private final Consumer<TurSonucu> turBitti;
    private final Consumer<Exception> hataOlustu;
    private final Timer timer;

    public Zamanlayici(IzlemeServisi izlemeServisi, int saatBasinaSaniye,
                       Consumer<TurSonucu> turBitti, Consumer<Exception> hataOlustu) {
        this.izlemeServisi = izlemeServisi;
        this.turBitti = turBitti;
        this.hataOlustu = hataOlustu;
        this.timer = new Timer(saniyeyiMilisaniyeyeCevir(saatBasinaSaniye), olay -> tetikle());
    }

    public void tetikle() {
        try {
            turBitti.accept(izlemeServisi.birSaatIlerle());
        } catch (VeriTabaniException e) {
            durdur();
            hataOlustu.accept(e);
        }
    }

    public void baslat() {
        timer.start();
    }

    public void durdur() {
        timer.stop();
    }

    public boolean calisiyorMu() {
        return timer.isRunning();
    }

    public void setSaatBasinaSaniye(int saniye) {
        int gecikme = saniyeyiMilisaniyeyeCevir(saniye);
        timer.setDelay(gecikme);
        timer.setInitialDelay(gecikme);
        if (timer.isRunning()) {
            timer.restart();
        }
    }

    private static int saniyeyiMilisaniyeyeCevir(int saniye) {
        if (saniye <= 0) {
            throw new IllegalArgumentException("Saat başına süre pozitif olmalıdır.");
        }
        return saniye * 1000;
    }
}
