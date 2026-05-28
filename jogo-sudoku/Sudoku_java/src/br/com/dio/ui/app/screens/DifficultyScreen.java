package br.com.dio.ui.app.screens;

import br.com.dio.ui.app.Difficulty;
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

public class DifficultyScreen extends JPanel {

    public DifficultyScreen(final Navigation nav) {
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
        card.setMaximumSize(new Dimension(520, 520));

        var title = new JLabel("Escolha a dificuldade");
        title.setFont(Theme.FONT_TITLE.deriveFont(28f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        var caption = new JLabel("Mais difícil = menos números iniciais no tabuleiro");
        caption.setFont(Theme.FONT_BODY.deriveFont(12f));
        caption.setForeground(Theme.MUTED);
        caption.setAlignmentX(Component.CENTER_ALIGNMENT);

        var easy = new PrimaryButton("Fácil");
        easy.setAlignmentX(Component.CENTER_ALIGNMENT);
        easy.addActionListener(e -> nav.startGame(Difficulty.EASY));
        easy.setMaximumSize(new Dimension(360, 48));

        var medium = new PrimaryButton("Médio");
        medium.setAlignmentX(Component.CENTER_ALIGNMENT);
        medium.addActionListener(e -> nav.startGame(Difficulty.MEDIUM));
        medium.setMaximumSize(new Dimension(360, 48));

        var hard = new PrimaryButton("Difícil");
        hard.setAlignmentX(Component.CENTER_ALIGNMENT);
        hard.addActionListener(e -> nav.startGame(Difficulty.HARD));
        hard.setMaximumSize(new Dimension(360, 48));

        var back = new SecondaryButton("Voltar");
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> nav.showHome());
        back.setMaximumSize(new Dimension(360, 48));

        add(Box.createVerticalGlue());
        add(card);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(caption);
        card.add(Box.createVerticalStrut(20));
        card.add(easy);
        card.add(Box.createVerticalStrut(14));
        card.add(medium);
        card.add(Box.createVerticalStrut(14));
        card.add(hard);
        card.add(Box.createVerticalStrut(26));
        card.add(back);
        add(Box.createVerticalGlue());
    }
}

