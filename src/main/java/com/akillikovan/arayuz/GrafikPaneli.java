package com.akillikovan.arayuz;

import com.akillikovan.model.Olcum;
import com.akillikovan.model.SensorTuru;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class GrafikPaneli extends JPanel {

    private static final int SOL = 64;
    private static final int SAG = 28;
    private static final int UST = 40;
    private static final int ALT = 44;
    private static final int YATAY_CIZGI_SAYISI = 4;
    private static final Color IZGARA = new Color(0xEFE7D6);
    private static final Color ALAN = new Color(242, 169, 0, 45);

    private List<Olcum> olcumler = new ArrayList<>();
    private SensorTuru tur = SensorTuru.SICAKLIK;
    private double[] esikler = new double[0];

    public GrafikPaneli() {
        setBackground(Tema.KART);
        setBorder(BorderFactory.createLineBorder(Tema.CIZGI));
        setPreferredSize(new Dimension(760, 340));
    }

    public void veriAyarla(SensorTuru tur, List<Olcum> olcumler, double... esikler) {
        this.tur = tur;
        this.olcumler = new ArrayList<>(olcumler);
        this.esikler = esikler.clone();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (olcumler.size() < 2) {
            g2.setFont(Tema.YAZI);
            g2.setColor(Tema.SOLUK_YAZI);
            g2.drawString("Grafik için en az iki ölçüm gerekli.", SOL, getHeight() / 2);
            g2.dispose();
            return;
        }

        int genislik = getWidth() - SOL - SAG;
        int yukseklik = getHeight() - UST - ALT;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Olcum olcum : olcumler) {
            min = Math.min(min, olcum.getDeger());
            max = Math.max(max, olcum.getDeger());
        }
        for (double esik : esikler) {
            min = Math.min(min, esik);
            max = Math.max(max, esik);
        }
        double pay = Math.max((max - min) * 0.12, 0.5);
        min -= pay;
        max += pay;

        g2.setFont(Tema.KALIN);
        g2.setColor(Tema.KAHVE);
        g2.drawString(tur.getEtiket() + " (" + tur.getBirim() + ")  ·  son " + olcumler.size() + " saatlik ölçüm",
                SOL, 24);

        izgaraCiz(g2, min, max, genislik, yukseklik);
        esikleriCiz(g2, min, max, genislik, yukseklik);
        cizgiCiz(g2, min, max, genislik, yukseklik);
        zamanEtiketleriCiz(g2, genislik, yukseklik);
        g2.dispose();
    }

    private void izgaraCiz(Graphics2D g2, double min, double max, int genislik, int yukseklik) {
        g2.setFont(Tema.KUCUK);
        FontMetrics olcu = g2.getFontMetrics();
        for (int i = 0; i <= YATAY_CIZGI_SAYISI; i++) {
            double deger = min + (max - min) * i / YATAY_CIZGI_SAYISI;
            int y = yKonumu(deger, min, max, yukseklik);
            g2.setColor(IZGARA);
            g2.drawLine(SOL, y, SOL + genislik, y);
            String etiket = Bicim.sayi(deger);
            g2.setColor(Tema.SOLUK_YAZI);
            g2.drawString(etiket, SOL - 10 - olcu.stringWidth(etiket), y + 4);
        }
    }

    private void esikleriCiz(Graphics2D g2, double min, double max, int genislik, int yukseklik) {
        Stroke kesikli = new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{6f, 5f}, 0f);
        g2.setFont(Tema.KUCUK);
        FontMetrics olcu = g2.getFontMetrics();
        for (double esik : esikler) {
            int y = yKonumu(esik, min, max, yukseklik);
            g2.setColor(Tema.KIRMIZI);
            g2.setStroke(kesikli);
            g2.drawLine(SOL, y, SOL + genislik, y);
            String etiket = "Eşik " + Bicim.sayi(esik);
            g2.drawString(etiket, SOL + genislik - olcu.stringWidth(etiket), y - 5);
        }
    }

    private void cizgiCiz(Graphics2D g2, double min, double max, int genislik, int yukseklik) {
        Path2D cizgi = new Path2D.Double();
        Path2D alan = new Path2D.Double();
        int taban = UST + yukseklik;
        double sonX = 0;
        double sonY = 0;
        for (int i = 0; i < olcumler.size(); i++) {
            double x = SOL + genislik * (double) i / (olcumler.size() - 1);
            double y = yKonumu(olcumler.get(i).getDeger(), min, max, yukseklik);
            if (i == 0) {
                cizgi.moveTo(x, y);
                alan.moveTo(x, taban);
                alan.lineTo(x, y);
            } else {
                cizgi.lineTo(x, y);
                alan.lineTo(x, y);
            }
            sonX = x;
            sonY = y;
        }
        alan.lineTo(sonX, taban);
        alan.closePath();

        g2.setColor(ALAN);
        g2.fill(alan);
        g2.setColor(Tema.BAL_KOYU);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cizgi);
        g2.fill(new Ellipse2D.Double(sonX - 4, sonY - 4, 8, 8));
    }

    private void zamanEtiketleriCiz(Graphics2D g2, int genislik, int yukseklik) {
        g2.setFont(Tema.KUCUK);
        g2.setColor(Tema.SOLUK_YAZI);
        FontMetrics olcu = g2.getFontMetrics();
        int sonIndeks = olcumler.size() - 1;
        int[] indeksler = {0, sonIndeks / 2, sonIndeks};
        for (int indeks : indeksler) {
            String etiket = Bicim.kisaZaman(olcumler.get(indeks).getZaman());
            int x = SOL + (int) Math.round(genislik * (double) indeks / sonIndeks);
            int yaziX = Math.max(SOL, Math.min(SOL + genislik - olcu.stringWidth(etiket), x - olcu.stringWidth(etiket) / 2));
            g2.drawString(etiket, yaziX, UST + yukseklik + 22);
        }
    }

    private static int yKonumu(double deger, double min, double max, int yukseklik) {
        return UST + (int) Math.round((max - deger) / (max - min) * yukseklik);
    }
}
