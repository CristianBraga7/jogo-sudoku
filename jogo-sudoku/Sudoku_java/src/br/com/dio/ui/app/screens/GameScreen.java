package br.com.dio.ui.app.screens;

import br.com.dio.service.BoardService;
import br.com.dio.ui.app.Difficulty;
import br.com.dio.ui.app.GameConfigFactory;
import br.com.dio.ui.app.Navigation;
import br.com.dio.ui.app.Theme;
import br.com.dio.ui.app.components.PrimaryButton;
import br.com.dio.ui.app.components.SecondaryButton;
import br.com.dio.ui.app.logic.SudokuHintEngine;
import br.com.dio.ui.app.logic.SudokuRules;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Map;

import static javax.swing.JOptionPane.*;

public class GameScreen extends JPanel {

    private final Navigation nav;

    private BoardService boardService;

    private final JPanel headerCard = new JPanel(new BorderLayout());
    private final JLabel title = new JLabel("Sudoku");
    private final JLabel subtitle = new JLabel(" ");
    private final JLabel timerLabel = new JLabel("00:00");
    private final JLabel statusLabel = new JLabel(" ");

    private final JPanel boardPanel = new JPanel(new GridLayout(9, 9, 0, 0));
    private SudokuCell[][] cells = new SudokuCell[9][9];

    private final JPanel actionsCard = new JPanel();
    private final JToggleButton notesToggle = new JToggleButton("Notas");

    private int selectedRow = -1;
    private int selectedCol = -1;

    private boolean validationEnabled = false;
    private br.com.dio.ui.app.logic.SudokuHint lastHint;

    private int elapsedSeconds = 0;
    private final Timer timer = new Timer(1000, e -> {
        elapsedSeconds++;
        timerLabel.setText(formatTime(elapsedSeconds));
    });

    public GameScreen(final Navigation nav) {
        this.nav = nav;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        buildHeader();
        buildBoardContainer();
        buildActions();

        var boardHost = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        boardHost.setOpaque(false);
        boardHost.add(wrapCard(boardPanel, 10));

        add(headerCard, BorderLayout.NORTH);
        add(boardHost, BorderLayout.CENTER);
        add(actionsCard, BorderLayout.SOUTH);
    }

    public void startNewGame(final Difficulty difficulty) {
        final Map<String, String> config = GameConfigFactory.forDifficulty(difficulty);
        this.boardService = new BoardService(config);

        title.setText("Sudoku");
        subtitle.setText(difficulty.getLabel() + " · clique na célula · 1–9 · Del · botão Lápis automático");
        statusLabel.setText(" ");
        statusLabel.setForeground(Theme.MUTED);
        validationEnabled = false;
        notesToggle.setSelected(false);
        notesToggle.setBackground(Theme.CHIP_BG);
        buildCellsFromService();

        elapsedSeconds = 0;
        timerLabel.setText(formatTime(elapsedSeconds));
        timer.restart();
    }

    private void buildHeader() {
        headerCard.setOpaque(true);
        headerCard.setBackground(Theme.HEADER_BG);
        headerCard.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        title.setFont(Theme.FONT_TITLE.deriveFont(20f));
        title.setForeground(Theme.TEXT);

        subtitle.setFont(Theme.FONT_BODY.deriveFont(12f));
        subtitle.setForeground(Theme.MUTED);

        timerLabel.setFont(Theme.FONT_BODY.deriveFont(Font.BOLD, 14f));
        timerLabel.setForeground(Theme.TEXT);
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerLabel.setOpaque(true);
        timerLabel.setBackground(Theme.CHIP_BG);
        timerLabel.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));

        statusLabel.setFont(Theme.FONT_BODY.deriveFont(Font.PLAIN, 12f));
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        var titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(4));
        titleStack.add(subtitle);

        var topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.add(titleStack, BorderLayout.WEST);
        topRow.add(timerLabel, BorderLayout.EAST);

        var statusRow = new JPanel(new BorderLayout());
        statusRow.setOpaque(false);
        statusRow.setBorder(new EmptyBorder(12, 0, 0, 0));
        statusRow.add(statusLabel, BorderLayout.CENTER);

        headerCard.add(topRow, BorderLayout.NORTH);
        headerCard.add(statusRow, BorderLayout.SOUTH);
    }

    private void buildBoardContainer() {
        boardPanel.setBackground(Theme.CARD);
        boardPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    private void buildActions() {
        actionsCard.setLayout(new BoxLayout(actionsCard, BoxLayout.Y_AXIS));
        actionsCard.setOpaque(true);
        actionsCard.setBackground(Theme.CARD);
        actionsCard.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        notesToggle.setFont(Theme.FONT_BUTTON.deriveFont(12f));
        notesToggle.setFocusPainted(false);
        notesToggle.setOpaque(true);
        notesToggle.setBackground(Theme.CHIP_BG);
        notesToggle.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        notesToggle.addActionListener(e -> {
            boolean enabled = notesToggle.isSelected();
            notesToggle.setBackground(enabled ? Theme.CELL_BG_SELECTED : Theme.CHIP_BG);
            forEachCell(c -> c.setNotesMode(enabled));
        });

        var hint = new PrimaryButton("Dica");
        hint.addActionListener(e -> {
            lastHint = null;

            var maybeHint = SudokuHintEngine.findHint(readGrid());
            if (maybeHint.isEmpty()) {
                statusLabel.setForeground(Theme.MUTED);
                statusLabel.setText("Sem dica lógica disponível agora");
                return;
            }

            var h = maybeHint.get();
            lastHint = h;
            selectCell(h.row(), h.col());
            statusLabel.setForeground(Theme.MUTED);
            statusLabel.setText("Dica: " + h.technique() + " · L" + (h.row() + 1) + " C" + (h.col() + 1) + " → " + h.value());
        });

        var pencil = new SecondaryButton("Lápis automático");
        pencil.setToolTipText("Preenche candidatos nas células vazias (como em apps de Sudoku)");
        pencil.addActionListener(e -> {
            final var g = readGrid();
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    final var cell = cells[r][c];
                    if (cell.getSpace().isFixed() || g[r][c] != null) {
                        cell.clearNotes();
                        continue;
                    }
                    cell.setAutoNotesFromMask(SudokuRules.candidateMask(g, r, c));
                }
            }
            statusLabel.setForeground(Theme.MUTED);
            statusLabel.setText("Candidatos atualizados conforme números já colocados");
        });

        var erase = new SecondaryButton("Apagar");
        erase.addActionListener(e -> {
            var cell = getSelectedCell();
            if (cell == null) return;
            cell.clearUserValue();
            refreshHighlights();
            if (validationEnabled) validateConflicts();
        });

        var reset = new SecondaryButton("Reiniciar");
        reset.addActionListener(e -> {
            var dialogResult = showConfirmDialog(this, "Deseja reiniciar a partida?", "Reiniciar", YES_NO_OPTION);
            if (dialogResult == YES_OPTION) {
                boardService.reset();
                forEachCell(c -> {
                    c.clearNotes();
                    c.refreshFromModel();
                });
                refreshHighlights();
                if (validationEnabled) validateConflicts();
                elapsedSeconds = 0;
                timerLabel.setText(formatTime(elapsedSeconds));
            }
        });

        var applyHint = new SecondaryButton("Aplicar dica");
        applyHint.addActionListener(e -> {
            if (lastHint == null) {
                showMessageDialog(this, "Use o botão Dica primeiro.");
                return;
            }
            var cell = cells[lastHint.row()][lastHint.col()];
            if (cell.getSpace().getActual() != null) return;
            if (cell.getSpace().isFixed()) return;
            cell.getSpace().setActual(lastHint.value());
            cell.clearNotes();
            cell.refreshFromModel();
            refreshHighlights();
            if (validationEnabled) validateConflicts();
            checkAutoWin();
        });

        var validate = new PrimaryButton("Validar");
        validate.addActionListener(e -> {
            validationEnabled = true;
            validateConflicts();
        });

        var clearValidation = new SecondaryButton("Limpar validação");
        clearValidation.addActionListener(e -> {
            validationEnabled = false;
            statusLabel.setText(" ");
            statusLabel.setForeground(Theme.MUTED);
            forEachCell(c -> c.setConflict(false));
        });

        var check = new SecondaryButton("Vitória");
        check.setToolTipText("Grade completa e válida pelas regras (linha, coluna, bloco)");
        check.addActionListener(e -> {
            final var g = readGrid();
            if (SudokuRules.isSolvedByRules(g)) {
                showWinDialog();
            } else if (!SudokuRules.isFull(g)) {
                showMessageDialog(this, "Ainda há células vazias.");
            } else if (SudokuRules.hasConflict(g)) {
                showMessageDialog(this, "Há números repetidos na linha, coluna ou bloco. Use Validar para ver.");
            } else {
                showMessageDialog(this, "Não foi possível validar a vitória.");
            }
        });

        var back = new SecondaryButton("Menu");
        back.addActionListener(e -> {
            timer.stop();
            nav.showHome();
        });

        var row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        row1.setOpaque(false);
        row1.add(back);
        row1.add(notesToggle);
        row1.add(pencil);
        row1.add(erase);
        row1.add(reset);

        var row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        row2.setOpaque(false);
        row2.add(hint);
        row2.add(applyHint);
        row2.add(clearValidation);
        row2.add(validate);
        row2.add(check);

        actionsCard.add(row1);
        actionsCard.add(Box.createVerticalStrut(6));
        actionsCard.add(row2);
    }

    private void buildCellsFromService() {
        boardPanel.removeAll();
        selectedRow = -1;
        selectedCol = -1;

        var spaces = boardService.getSpaces(); // [col][row]
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                var space = spaces.get(col).get(row);
                final int r = row;
                final int c = col;
                var cell = new SudokuCell(row, col, space, () -> selectCell(r, c), () -> {
                    refreshHighlights();
                    if (validationEnabled) validateConflicts();
                    checkAutoWin();
                });
                cell.setNotesMode(notesToggle.isSelected());
                cells[row][col] = cell;
                boardPanel.add(cell);
            }
        }

        revalidate();
        repaint();
    }

    private Integer[][] readGrid() {
        final Integer[][] grid = new Integer[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                grid[r][c] = cells[r][c].getSpace().getActual();
            }
        }
        return grid;
    }

    private void selectCell(final int row, final int col) {
        selectedRow = row;
        selectedCol = col;
        refreshHighlights();
        if (validationEnabled) validateConflicts();
    }

    private SudokuCell getSelectedCell() {
        if (selectedRow < 0 || selectedCol < 0) return null;
        return cells[selectedRow][selectedCol];
    }

    private void refreshHighlights() {
        final var sel = getSelectedCell();
        final Integer selectedValue = (sel == null) ? null : sel.getSpace().getActual();

        forEachCell(cell -> {
            boolean isSelected = cell.getRow() == selectedRow && cell.getCol() == selectedCol;
            boolean sameRow = cell.getRow() == selectedRow;
            boolean sameCol = cell.getCol() == selectedCol;
            boolean sameBox = sameBox(cell.getRow(), cell.getCol(), selectedRow, selectedCol);
            boolean highlight = (selectedRow >= 0) && (sameRow || sameCol || sameBox);

            boolean sameValue = selectedValue != null && selectedValue.equals(cell.getSpace().getActual());

            cell.setSelected(isSelected);
            cell.setHighlighted(highlight && !isSelected);
            cell.setSameValueHighlight(!isSelected && sameValue);
        });
    }

    private void validateConflicts() {
        // limpa antes
        forEachCell(c -> c.setConflict(false));
        statusLabel.setText("");

        int conflicts = 0;

        // linha
        for (int r = 0; r < 9; r++) {
            for (int c1 = 0; c1 < 9; c1++) {
                var v1 = cells[r][c1].getSpace().getActual();
                if (v1 == null) continue;
                for (int c2 = c1 + 1; c2 < 9; c2++) {
                    var v2 = cells[r][c2].getSpace().getActual();
                    if (v2 != null && v1.equals(v2)) {
                        cells[r][c1].setConflict(true);
                        cells[r][c2].setConflict(true);
                    }
                }
            }
        }

        // coluna
        for (int c = 0; c < 9; c++) {
            for (int r1 = 0; r1 < 9; r1++) {
                var v1 = cells[r1][c].getSpace().getActual();
                if (v1 == null) continue;
                for (int r2 = r1 + 1; r2 < 9; r2++) {
                    var v2 = cells[r2][c].getSpace().getActual();
                    if (v2 != null && v1.equals(v2)) {
                        cells[r1][c].setConflict(true);
                        cells[r2][c].setConflict(true);
                    }
                }
            }
        }

        // blocos 3x3
        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                for (int i = 0; i < 9; i++) {
                    int r1 = br + (i / 3);
                    int c1 = bc + (i % 3);
                    var v1 = cells[r1][c1].getSpace().getActual();
                    if (v1 == null) continue;
                    for (int j = i + 1; j < 9; j++) {
                        int r2 = br + (j / 3);
                        int c2 = bc + (j % 3);
                        var v2 = cells[r2][c2].getSpace().getActual();
                        if (v2 != null && v1.equals(v2)) {
                            cells[r1][c1].setConflict(true);
                            cells[r2][c2].setConflict(true);
                        }
                    }
                }
            }
        }

        // conta e mostra
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (cells[r][c].isConflict()) conflicts++;
            }
        }

        statusLabel.setText(conflicts > 0
                ? "Conflitos: mesmo número na linha, coluna ou bloco 3×3"
                : "Sem conflitos nas regras do Sudoku");
        statusLabel.setForeground(conflicts > 0 ? Theme.CELL_ERROR : Theme.SUCCESS);
    }

    private void checkAutoWin() {
        if (SudokuRules.isSolvedByRules(readGrid())) {
            showWinDialog();
        }
    }

    private void showWinDialog() {
        timer.stop();
        showMessageDialog(this, "Parabéns! Você concluiu o Sudoku em " + formatTime(elapsedSeconds) + ".");
    }

    private static boolean sameBox(int r1, int c1, int r2, int c2) {
        if (r2 < 0 || c2 < 0) return false;
        return (r1 / 3 == r2 / 3) && (c1 / 3 == c2 / 3);
    }

    private void forEachCell(final java.util.function.Consumer<SudokuCell> fn) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                fn.accept(cells[r][c]);
            }
        }
    }

    private static String formatTime(final int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return "%02d:%02d".formatted(m, s);
    }

    private static JComponent wrapCard(final JComponent content, final int outerPad) {
        content.setOpaque(true);
        content.setBackground(Theme.CARD);
        var outer = new JPanel(new BorderLayout());
        outer.setOpaque(true);
        outer.setBackground(Theme.CARD);
        outer.setBorder(new CompoundBorder(
                new LineBorder(Theme.OUTLINE, 1, true),
                new EmptyBorder(outerPad, outerPad, outerPad, outerPad)
        ));
        outer.add(content, BorderLayout.CENTER);
        return outer;
    }
}

