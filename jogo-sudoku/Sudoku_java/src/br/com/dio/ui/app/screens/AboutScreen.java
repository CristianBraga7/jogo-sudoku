package br.com.dio.ui.app.screens;

import br.com.dio.ui.app.Navigation;
import br.com.dio.ui.app.Theme;
import br.com.dio.ui.app.components.SecondaryButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Component;
import java.awt.Dimension;

public class AboutScreen extends JPanel {

    public AboutScreen(final Navigation nav) {
        setBackground(Theme.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(40, 32, 40, 32));

        var card = new JPanel();
        card.setBackground(Theme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(28, 28, 28, 28)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(560, 520));

        var title = new JLabel("Sobre");
        title.setFont(Theme.FONT_TITLE.deriveFont(26f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        var lead = new JLabel("Regras e informações do projeto");
        lead.setFont(Theme.FONT_BODY.deriveFont(12f));
        lead.setForeground(Theme.MUTED);
        lead.setAlignmentX(Component.LEFT_ALIGNMENT);

        var body = new JTextArea(
                "Sudoku é um jogo de lógica onde você preenche uma grade 9x9 com números de 1 a 9.\n\n" +
                "Regras:\n" +
                "• Cada linha deve ter 1 a 9 sem repetir\n" +
                "• Cada coluna deve ter 1 a 9 sem repetir\n" +
                "• Cada bloco 3x3 deve ter 1 a 9 sem repetir\n\n" +
                "Nesta versão:\n" +
                "• Validação opcional marca conflitos (mesmo número na linha/coluna/bloco)\n" +
                "• Lápis automático preenche candidatos como em apps populares\n" +
                "• Dicas usam propagação (Pointing, pares óbvios) e colocações por candidato único\n" +
                "• Vitória quando a grade está cheia e válida pelas regras\n\n" +
                "Projeto: Sudoku Java\n" +
                "Autor: (edite aqui e coloque seu nome)\n"
        );
        body.setFont(Theme.FONT_BODY.deriveFont(14f));
        body.setForeground(Theme.TEXT);
        body.setBackground(Theme.CARD);
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setBorder(new EmptyBorder(0, 0, 0, 0));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        var scroll = new JScrollPane(body);
        scroll.setOpaque(true);
        scroll.setBackground(Theme.CARD);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setBorder(new LineBorder(Theme.OUTLINE, 1, true));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setMaximumSize(new Dimension(520, 320));
        scroll.setPreferredSize(new Dimension(520, 280));

        var back = new SecondaryButton("Voltar");
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> nav.showHome());

        add(Box.createVerticalGlue());
        add(card);
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(lead);
        card.add(Box.createVerticalStrut(16));
        card.add(scroll);
        card.add(Box.createVerticalStrut(16));
        card.add(back);
        add(Box.createVerticalGlue());
    }
}
