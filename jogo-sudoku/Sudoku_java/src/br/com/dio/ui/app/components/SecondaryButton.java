package br.com.dio.ui.app.components;

import br.com.dio.ui.app.Theme;

import javax.swing.JButton;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Cursor;

public class SecondaryButton extends JButton {

    public SecondaryButton(final String text) {
        super(text);
        setFont(Theme.FONT_BUTTON);
        setForeground(Theme.TEXT);
        setBackground(Color.WHITE);
        setBorder(new CompoundBorder(new LineBorder(Theme.OUTLINE, 1, true), new EmptyBorder(10, 18, 10, 18)));
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}

