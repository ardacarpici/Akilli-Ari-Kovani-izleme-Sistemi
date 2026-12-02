package com.akillikovan.arayuz;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class FormPaneli extends JPanel {

    private int satir;

    public FormPaneli() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public void satirEkle(String etiketMetni, JComponent alan) {
        GridBagConstraints kisit = new GridBagConstraints();
        kisit.gridx = 0;
        kisit.gridy = satir;
        kisit.anchor = GridBagConstraints.LINE_START;
        kisit.insets = new Insets(6, 0, 6, 14);
        JLabel etiket = new JLabel(etiketMetni);
        etiket.setFont(Tema.KALIN);
        etiket.setForeground(Tema.KAHVE);
        add(etiket, kisit);

        kisit.gridx = 1;
        kisit.weightx = 1.0;
        kisit.fill = GridBagConstraints.HORIZONTAL;
        kisit.insets = new Insets(6, 0, 6, 0);
        add(alan, kisit);
        satir++;
    }
}
