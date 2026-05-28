package br.com.dio.ui.app.screens;

import br.com.dio.ui.app.Navigation;
import br.com.dio.ui.app.Theme;
import br.com.dio.ui.app.components.PrimaryButton;
import br.com.dio.ui.app.components.SecondaryButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Component;
import java.awt.Dimension;

public class HomeScreen extends JPanel {

    public HomeScreen(final Navigation nav) {
        setBackground(Theme.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(40, 32, 40, 32));

        var card = new JPanel();
        card.setBackground(Theme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(36, 36, 36, 36)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(520, 460));

        var title = new JLabel("Sudoku");
        title.setFont(Theme.FONT_TITLE.deriveFont(36f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        var subtitle = new JLabel("Uma experiência moderna e simples para jogar.");
        subtitle.setFont(Theme.FONT_BODY.deriveFont(16f));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        var tag = new JLabel("Grade 9×9 · dicas lógicas · validação por regras");
        tag.setFont(Theme.FONT_BODY.deriveFont(12f));
        tag.setForeground(Theme.MUTED);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        var play = new PrimaryButton("Jogar");
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.addActionListener(e -> nav.showDifficulty());
        play.setMaximumSize(new Dimension(360, 48));

        var about = new SecondaryButton("Sobre");
        about.setAlignmentX(Component.CENTER_ALIGNMENT);
        about.addActionListener(e -> nav.showAbout());
        about.setMaximumSize(new Dimension(360, 48));

        add(Box.createVerticalGlue());
        add(card);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(8));
        card.add(tag);
        card.add(Box.createVerticalStrut(22));
        card.add(play);
        card.add(Box.createVerticalStrut(14));
        card.add(about);
        add(Box.createVerticalGlue());
    }
}

