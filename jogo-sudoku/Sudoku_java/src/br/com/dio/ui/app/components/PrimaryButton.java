package br.com.dio.ui.app.components;

import br.com.dio.ui.app.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PrimaryButton extends JButton {

    public PrimaryButton(final String text) {
        super(text);
        setFont(Theme.FONT_BUTTON);
        setForeground(java.awt.Color.WHITE);
        setBackground(Theme.PRIMARY);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) setBackground(Theme.PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) setBackground(Theme.PRIMARY);
            }
        });
    }
}

