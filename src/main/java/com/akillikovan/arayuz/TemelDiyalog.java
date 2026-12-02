package com.akillikovan.arayuz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public abstract class TemelDiyalog extends JDialog {

    protected TemelDiyalog(Window sahip, String baslik) {
        super(sahip, baslik, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(olay -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    protected void icerikYerlestir(String ustBaslik, JComponent govde, JButton varsayilanButon, JButton... digerButonlar) {
        JPanel kok = new JPanel(new BorderLayout(0, 16));
        kok.setBackground(Tema.ARKA_PLAN);
        kok.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel baslik = new JLabel(ustBaslik);
        baslik.setFont(Tema.ALT_BASLIK);
        baslik.setForeground(Tema.KAHVE);
        kok.add(baslik, BorderLayout.NORTH);
        kok.add(govde, BorderLayout.CENTER);

        JPanel butonCubugu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonCubugu.setOpaque(false);
        for (JButton buton : digerButonlar) {
            butonCubugu.add(buton);
        }
        butonCubugu.add(varsayilanButon);
        kok.add(butonCubugu, BorderLayout.SOUTH);

        setContentPane(kok);
        getRootPane().setDefaultButton(varsayilanButon);
        pack();
        setLocationRelativeTo(getOwner());
    }
}
