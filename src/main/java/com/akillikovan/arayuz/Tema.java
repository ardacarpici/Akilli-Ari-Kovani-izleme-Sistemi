package com.akillikovan.arayuz;

import com.akillikovan.model.AlarmSeviyesi;
import com.akillikovan.model.KovanDurumu;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public final class Tema {

    public static final Color BAL = new Color(0xF2A900);
    public static final Color BAL_KOYU = new Color(0xB97A00);
    public static final Color BAL_ACIK = new Color(0xFFF4D6);
    public static final Color KAHVE = new Color(0x3E2C1C);
    public static final Color ARKA_PLAN = new Color(0xFBF7EF);
    public static final Color KART = Color.WHITE;
    public static final Color CIZGI = new Color(0xE4D9C4);
    public static final Color SOLUK_YAZI = new Color(0x7A6E62);
    public static final Color YESIL = new Color(0x2E7D32);
    public static final Color TURUNCU = new Color(0xE65100);
    public static final Color KIRMIZI = new Color(0xC62828);
    public static final Color MAVI = new Color(0x1565C0);

    public static final Font YAZI = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font KALIN = YAZI.deriveFont(Font.BOLD);
    public static final Font KUCUK = YAZI.deriveFont(12f);
    public static final Font ALT_BASLIK = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font BASLIK = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font BUYUK_DEGER = new Font(Font.SANS_SERIF, Font.BOLD, 15);

    private Tema() {
    }

    public static void uygula() {
        UIManager.put("control", ARKA_PLAN);
        UIManager.put("nimbusBase", new Color(0x6B5233));
        UIManager.put("nimbusFocus", BAL);
        UIManager.put("nimbusSelectionBackground", BAL_KOYU);
        UIManager.put("nimbusSelection", BAL_KOYU);
        UIManager.put("textHighlight", BAL);
        try {
            for (UIManager.LookAndFeelInfo bilgi : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(bilgi.getName())) {
                    UIManager.setLookAndFeel(bilgi.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("Nimbus teması yüklenemedi, varsayılan tema kullanılacak: " + e.getMessage());
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", YAZI);
        UIManager.put("Table.alternateRowColor", new Color(0xFFFBF2));
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.cancelButtonText", "İptal");
        UIManager.put("OptionPane.okButtonText", "Tamam");
    }

    public static Color durumRengi(KovanDurumu durum) {
        return switch (durum) {
            case NORMAL -> YESIL;
            case UYARI -> TURUNCU;
            case KRITIK -> KIRMIZI;
        };
    }

    public static Color seviyeRengi(AlarmSeviyesi seviye) {
        return switch (seviye) {
            case BILGI -> MAVI;
            case UYARI -> TURUNCU;
            case KRITIK -> KIRMIZI;
        };
    }

    public static JButton anaButon(String metin) {
        return duzButon(metin, BAL, BAL_KOYU, KAHVE, BAL_KOYU, YAZI);
    }

    public static JButton ikincilButon(String metin) {
        return duzButon(metin, KART, BAL_ACIK, KAHVE, CIZGI, YAZI);
    }

    public static JButton kucukButon(String metin) {
        JButton buton = duzButon(metin, KART, BAL_ACIK, KAHVE, CIZGI, KUCUK);
        buton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CIZGI),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return buton;
    }

    public static JButton tehlikeButonu(String metin) {
        JButton buton = kucukButon(metin);
        buton.setForeground(KIRMIZI);
        return buton;
    }

    public static JLabel rozet(String metin, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setOpaque(true);
        etiket.setBackground(renk);
        etiket.setForeground(Color.WHITE);
        etiket.setFont(KUCUK.deriveFont(Font.BOLD));
        etiket.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return etiket;
    }

    public static Icon logo(int boyut) {
        return new PetekLogosu(boyut);
    }

    private static JButton duzButon(String metin, Color arka, Color ustundeArka, Color yazi, Color kenar, Font font) {
        JButton buton = new JButton(metin);
        buton.setFont(font.deriveFont(Font.BOLD));
        buton.setForeground(yazi);
        buton.setBackground(arka);
        buton.setContentAreaFilled(false);
        buton.setOpaque(true);
        buton.setFocusPainted(false);
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        buton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(kenar),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        buton.getModel().addChangeListener(olay ->
                buton.setBackground(buton.getModel().isRollover() ? ustundeArka : arka));
        return buton;
    }

    private static final class PetekLogosu implements Icon {

        private final int boyut;

        private PetekLogosu(int boyut) {
            this.boyut = boyut;
        }

        @Override
        public void paintIcon(Component bilesen, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double r = boyut / 4.2;
            double w = Math.sqrt(3) * r;
            double[][] merkezler = {
                {x + boyut / 2.0, y + r + 1},
                {x + boyut / 2.0 - w / 2, y + r * 2.5 + 1},
                {x + boyut / 2.0 + w / 2, y + r * 2.5 + 1}
            };
            g2.setStroke(new BasicStroke(1.5f));
            for (double[] merkez : merkezler) {
                Path2D altigen = altigen(merkez[0], merkez[1], r - 1);
                g2.setColor(BAL);
                g2.fill(altigen);
                g2.setColor(BAL_KOYU);
                g2.draw(altigen);
            }
            g2.dispose();
        }

        private static Path2D altigen(double cx, double cy, double r) {
            Path2D yol = new Path2D.Double();
            for (int i = 0; i < 6; i++) {
                double aci = Math.toRadians(60 * i - 90);
                double px = cx + r * Math.cos(aci);
                double py = cy + r * Math.sin(aci);
                if (i == 0) {
                    yol.moveTo(px, py);
                } else {
                    yol.lineTo(px, py);
                }
            }
            yol.closePath();
            return yol;
        }

        @Override
        public int getIconWidth() {
            return boyut;
        }

        @Override
        public int getIconHeight() {
            return boyut;
        }
    }
}
