package br.com.dio.ui.app.logic;

/**
 * Regras e utilitários de Sudoku alinhados a jogos comuns: candidatos (máscara de bits),
 * conflitos e vitória só por regras (grade cheia + sem repetição).
 */
public final class SudokuRules {
    private SudokuRules() {}

    private static final int ALL_DIGITS = 0x1FF;

    /** Máscara de candidatos (bits 0–8 = dígitos 1–9) para célula vazia; 0 se preenchida. */
    public static int candidateMask(final Integer[][] grid, final int row, final int col) {
        if (grid[row][col] != null) {
            return 0;
        }
        int used = 0;
        for (int i = 0; i < 9; i++) {
            if (grid[row][i] != null) {
                used |= 1 << (grid[row][i] - 1);
            }
            if (grid[i][col] != null) {
                used |= 1 << (grid[i][col] - 1);
            }
        }
        final int br = (row / 3) * 3;
        final int bc = (col / 3) * 3;
        for (int r = br; r < br + 3; r++) {
            for (int c = bc; c < bc + 3; c++) {
                if (grid[r][c] != null) {
                    used |= 1 << (grid[r][c] - 1);
                }
            }
        }
        return ALL_DIGITS & ~used;
    }

    public static boolean isFull(final Integer[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /** true se houver o mesmo dígito duas vezes na linha, coluna ou bloco. */
    public static boolean hasConflict(final Integer[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c1 = 0; c1 < 9; c1++) {
                final var v1 = grid[r][c1];
                if (v1 == null) {
                    continue;
                }
                for (int c2 = c1 + 1; c2 < 9; c2++) {
                    final var v2 = grid[r][c2];
                    if (v2 != null && v1.equals(v2)) {
                        return true;
                    }
                }
            }
        }
        for (int c = 0; c < 9; c++) {
            for (int r1 = 0; r1 < 9; r1++) {
                final var v1 = grid[r1][c];
                if (v1 == null) {
                    continue;
                }
                for (int r2 = r1 + 1; r2 < 9; r2++) {
                    final var v2 = grid[r2][c];
                    if (v2 != null && v1.equals(v2)) {
                        return true;
                    }
                }
            }
        }
        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                for (int i = 0; i < 9; i++) {
                    final int r1 = br + (i / 3);
                    final int c1 = bc + (i % 3);
                    final var v1 = grid[r1][c1];
                    if (v1 == null) {
                        continue;
                    }
                    for (int j = i + 1; j < 9; j++) {
                        final int r2 = br + (j / 3);
                        final int c2 = bc + (j % 3);
                        final var v2 = grid[r2][c2];
                        if (v2 != null && v1.equals(v2)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isSolvedByRules(final Integer[][] grid) {
        return isFull(grid) && !hasConflict(grid);
    }

    public static int bitCount(final int mask) {
        return Integer.bitCount(mask);
    }

    public static int onlyDigit(final int mask) {
        return Integer.numberOfTrailingZeros(mask) + 1;
    }
}
