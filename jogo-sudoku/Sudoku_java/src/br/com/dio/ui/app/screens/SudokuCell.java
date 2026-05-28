package br.com.dio.ui.app.screens;

import br.com.dio.model.Space;
import br.com.dio.ui.app.Theme;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Set;
import java.util.TreeSet;

public class SudokuCell extends JPanel {

    private final int row;
    private final int col;
    private final Space space;

    private final JLabel valueLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel notesLabel = new JLabel("", SwingConstants.LEFT);

    private final Set<Integer> notes = new TreeSet<>();

    private boolean notesMode = false;
    private boolean selected = false;
    private boolean highlighted = false;
    private boolean sameValueHighlight = false;
    private boolean conflict = false;

    public SudokuCell(final int row, final int col, final Space space, final Runnable onSelect, final Runnable onChange) {
        this.row = row;
        this.col = col;
        this.space = space;

        setLayout(new BorderLayout());
        setBackground(Theme.CELL_BG);
        setOpaque(true);

        valueLabel.setFont(Theme.FONT_CELL.deriveFont(20f));
        valueLabel.setForeground(space.isFixed() ? Theme.CELL_FIXED : Theme.CELL_USER);

        notesLabel.setFont(Theme.FONT_NOTES.deriveFont(9f));
        notesLabel.setForeground(Theme.MUTED);
        notesLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));

        add(notesLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);

        setPreferredSize(new Dimension(48, 48));
        setFocusable(true);

        // bordas mais fortes nos blocos 3x3 (separadores internos + borda externa)
        final int thin = 1;
        final int thick = 3;
        int top = (row % 3 == 0) ? thick : thin;
        int left = (col % 3 == 0) ? thick : thin;
        int bottom = ((row % 3 == 2) || row == 8) ? thick : thin;
        int right = ((col % 3 == 2) || col == 8) ? thick : thin;
        setBorder(new MatteBorder(top, left, bottom, right, Theme.OUTLINE_STRONG));

        refreshFromModel();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                onSelect.run();
            }
        });

        // key bindings (1-9, backspace/delete, setas)
        var im = getInputMap(JComponent.WHEN_FOCUSED);
        var am = getActionMap();

        for (int n = 1; n <= 9; n++) {
            final int digit = n;
            im.put(KeyStroke.getKeyStroke(String.valueOf(n)), "digit_" + n);
            im.put(KeyStroke.getKeyStroke("NUMPAD" + n), "digit_np_" + n);
            am.put("digit_" + n, new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    handleDigit(digit);
                    onChange.run();
                }
            });
            am.put("digit_np_" + n, am.get("digit_" + n));
        }

        im.put(KeyStroke.getKeyStroke("BACK_SPACE"), "clear");
        im.put(KeyStroke.getKeyStroke("DELETE"), "clear");
        am.put("clear", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                clearUserValue();
                onChange.run();
            }
        });
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public Space getSpace() { return space; }

    public void setNotesMode(final boolean notesMode) {
        this.notesMode = notesMode;
    }

    public void setSelected(final boolean selected) {
        this.selected = selected;
        repaintState();
    }

    public void setHighlighted(final boolean highlighted) {
        this.highlighted = highlighted;
        repaintState();
    }

    public void setSameValueHighlight(final boolean sameValueHighlight) {
        this.sameValueHighlight = sameValueHighlight;
        repaintState();
    }

    public void setConflict(final boolean conflict) {
        this.conflict = conflict;
        repaintState();
    }

    public void refreshFromModel() {
        var actual = space.getActual();
        valueLabel.setText(actual == null ? "" : String.valueOf(actual));
        valueLabel.setForeground(space.isFixed() ? Theme.CELL_FIXED : Theme.CELL_USER);
        repaintState();
    }

    public boolean isConflict() {
        return conflict;
    }

    public void clearNotes() {
        notes.clear();
        notesLabel.setText("");
    }

    /** Preenche anotações a partir da máscara de candidatos (bits 0–8 = dígitos 1–9), estilo apps de Sudoku. */
    public void setAutoNotesFromMask(final int mask) {
        if (space.isFixed() || space.getActual() != null) {
            clearNotes();
            return;
        }
        notes.clear();
        for (int d = 0; d < 9; d++) {
            if ((mask & (1 << d)) != 0) {
                notes.add(d + 1);
            }
        }
        notesLabel.setText(notes.isEmpty() ? "" : joinNotes());
        repaintState();
    }

    public void clearUserValue() {
        if (space.isFixed()) return;
        space.clearSpace();
        refreshFromModel();
    }

    private void handleDigit(final int digit) {
        if (space.isFixed()) return;

        if (notesMode) {
            if (notes.contains(digit)) notes.remove(digit);
            else notes.add(digit);
            notesLabel.setText(notes.isEmpty() ? "" : joinNotes());
            return;
        }

        space.setActual(digit);
        clearNotes();
        refreshFromModel();
    }

    private String joinNotes() {
        var sb = new StringBuilder();
        for (var n : notes) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(n);
        }
        return sb.toString();
    }

    private void repaintState() {
        Color bg = Theme.CELL_BG;
        if (sameValueHighlight) bg = Theme.CELL_BG_SAME_VALUE;
        if (highlighted) bg = Theme.CELL_BG_HIGHLIGHT;
        if (selected) bg = Theme.CELL_BG_SELECTED;

        // conflito (validação Sudoku) — não revela solução, só repetições
        if (isConflict() && !selected) {
            bg = Theme.CELL_BG_ERROR;
        }
        setBackground(bg);

        if (isConflict()) {
            valueLabel.setForeground(Theme.CELL_ERROR);
        } else {
            valueLabel.setForeground(space.isFixed() ? Theme.CELL_FIXED : Theme.CELL_USER);
        }

        repaint();
    }
}

