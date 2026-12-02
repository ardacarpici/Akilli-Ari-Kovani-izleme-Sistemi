package com.akillikovan.arayuz;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public final class TabloYardimcisi {

    private TabloYardimcisi() {
    }

    public static DefaultTableModel model(String... sutunlar) {
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
    }

    public static JTable tablo(DefaultTableModel model) {
        JTable tablo = new JTable(model);
        tablo.setRowHeight(26);
        tablo.setFillsViewportHeight(true);
        tablo.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tablo.getTableHeader().setReorderingAllowed(false);
        tablo.getTableHeader().setFont(Tema.KALIN);
        return tablo;
    }

    public static JScrollPane kaydirma(JTable tablo) {
        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createLineBorder(Tema.CIZGI));
        return kaydirma;
    }

    public static void sutunGenislikleri(JTable tablo, int... genislikler) {
        for (int i = 0; i < genislikler.length && i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
        }
    }
}
