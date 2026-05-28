package br.com.dio.ui.app.logic;

import java.util.Optional;

/**
 * Dicas no estilo de apps de Sudoku: propaga eliminações (Pointing / pares óbvios)
 * e só então procura colocações por candidato único ou lugar único.
 */
public final class SudokuHintEngine {
    private SudokuHintEngine() {}

    public static Optional<SudokuHint> findHint(final Integer[][] grid) {
        final int[][] masks = buildInitialMasks(grid);
        propagateTechniques(masks, grid);
        return findPlacementFromMasks(masks, grid);
    }

    private static int[][] buildInitialMasks(final Integer[][] grid) {
        final int[][] m = new int[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                m[r][c] = grid[r][c] != null ? 0 : SudokuRules.candidateMask(grid, r, c);
            }
        }
        return m;
    }

    /** Repete Pointing + Naked Pairs até estabilizar (como solvers humanos). */
    private static void propagateTechniques(final int[][] masks, final Integer[][] grid) {
        boolean progress = true;
        while (progress) {
            progress = false;
            progress |= applyPointing(masks, grid);
            progress |= applyNakedPairsRows(masks, grid);
            progress |= applyNakedPairsCols(masks, grid);
            progress |= applyNakedPairsBoxes(masks, grid);
        }
    }

    /**
     * Pointing / Claiming: no bloco, se o dígito só aparece numa linha (ou coluna),
     * remove esse candidato do restante da linha (ou coluna) fora do bloco.
     */
    private static boolean applyPointing(final int[][] masks, final Integer[][] grid) {
        boolean changed = false;
        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                for (int d = 0; d < 9; d++) {
                    final int bit = 1 << d;
                    final boolean[] rows = new boolean[3];
                    final boolean[] cols = new boolean[3];
                    int cnt = 0;
                    for (int r = br; r < br + 3; r++) {
                        for (int c = bc; c < bc + 3; c++) {
                            if (grid[r][c] == null && (masks[r][c] & bit) != 0) {
                                cnt++;
                                rows[r - br] = true;
                                cols[c - bc] = true;
                            }
                        }
                    }
                    if (cnt == 0) {
                        continue;
                    }
                    int rowCount = 0;
                    int onlyRi = -1;
                    for (int i = 0; i < 3; i++) {
                        if (rows[i]) {
                            rowCount++;
                            onlyRi = i;
                        }
                    }
                    if (rowCount == 1) {
                        final int r0 = br + onlyRi;
                        for (int c = 0; c < 9; c++) {
                            if (c >= bc && c < bc + 3) {
                                continue;
                            }
                            if (grid[r0][c] == null && (masks[r0][c] & bit) != 0) {
                                masks[r0][c] &= ~bit;
                                changed = true;
                            }
                        }
                    }
                    int colCount = 0;
                    onlyRi = -1;
                    for (int i = 0; i < 3; i++) {
                        if (cols[i]) {
                            colCount++;
                            onlyRi = i;
                        }
                    }
                    if (colCount == 1) {
                        final int c0 = bc + onlyRi;
                        for (int r = 0; r < 9; r++) {
                            if (r >= br && r < br + 3) {
                                continue;
                            }
                            if (grid[r][c0] == null && (masks[r][c0] & bit) != 0) {
                                masks[r][c0] &= ~bit;
                                changed = true;
                            }
                        }
                    }
                }
            }
        }
        return changed;
    }

    private static boolean applyNakedPairsRows(final int[][] masks, final Integer[][] grid) {
        boolean changed = false;
        for (int r = 0; r < 9; r++) {
            for (int c1 = 0; c1 < 9; c1++) {
                if (grid[r][c1] != null) {
                    continue;
                }
                final int m1 = masks[r][c1];
                if (SudokuRules.bitCount(m1) != 2) {
                    continue;
                }
                for (int c2 = c1 + 1; c2 < 9; c2++) {
                    if (grid[r][c2] != null) {
                        continue;
                    }
                    if (masks[r][c2] != m1) {
                        continue;
                    }
                    for (int c = 0; c < 9; c++) {
                        if (c == c1 || c == c2 || grid[r][c] != null) {
                            continue;
                        }
                        final int old = masks[r][c];
                        masks[r][c] &= ~m1;
                        if (masks[r][c] != old) {
                            changed = true;
                        }
                    }
                }
            }
        }
        return changed;
    }

    private static boolean applyNakedPairsCols(final int[][] masks, final Integer[][] grid) {
        boolean changed = false;
        for (int c = 0; c < 9; c++) {
            for (int r1 = 0; r1 < 9; r1++) {
                if (grid[r1][c] != null) {
                    continue;
                }
                final int m1 = masks[r1][c];
                if (SudokuRules.bitCount(m1) != 2) {
                    continue;
                }
                for (int r2 = r1 + 1; r2 < 9; r2++) {
                    if (grid[r2][c] != null) {
                        continue;
                    }
                    if (masks[r2][c] != m1) {
                        continue;
                    }
                    for (int r = 0; r < 9; r++) {
                        if (r == r1 || r == r2 || grid[r][c] != null) {
                            continue;
                        }
                        final int old = masks[r][c];
                        masks[r][c] &= ~m1;
                        if (masks[r][c] != old) {
                            changed = true;
                        }
                    }
                }
            }
        }
        return changed;
    }

    private static boolean applyNakedPairsBoxes(final int[][] masks, final Integer[][] grid) {
        boolean changed = false;
        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                final int[] idx = new int[9];
                int n = 0;
                for (int r = br; r < br + 3; r++) {
                    for (int c = bc; c < bc + 3; c++) {
                        idx[n++] = r * 9 + c;
                    }
                }
                for (int i = 0; i < 9; i++) {
                    final int p1 = idx[i];
                    final int r1 = p1 / 9;
                    final int c1 = p1 % 9;
                    if (grid[r1][c1] != null) {
                        continue;
                    }
                    final int m1 = masks[r1][c1];
                    if (SudokuRules.bitCount(m1) != 2) {
                        continue;
                    }
                    for (int j = i + 1; j < 9; j++) {
                        final int p2 = idx[j];
                        final int r2 = p2 / 9;
                        final int c2 = p2 % 9;
                        if (grid[r2][c2] != null) {
                            continue;
                        }
                        if (masks[r2][c2] != m1) {
                            continue;
                        }
                        for (int k = 0; k < 9; k++) {
                            if (k == i || k == j) {
                                continue;
                            }
                            final int p = idx[k];
                            final int r = p / 9;
                            final int c = p % 9;
                            if (grid[r][c] != null) {
                                continue;
                            }
                            final int old = masks[r][c];
                            masks[r][c] &= ~m1;
                            if (masks[r][c] != old) {
                                changed = true;
                            }
                        }
                    }
                }
            }
        }
        return changed;
    }

    private static Optional<SudokuHint> findPlacementFromMasks(final int[][] masks, final Integer[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] != null) {
                    continue;
                }
                final int m = masks[r][c];
                if (SudokuRules.bitCount(m) == 1) {
                    final int v = SudokuRules.onlyDigit(m);
                    return Optional.of(new SudokuHint(r, c, v, "Único candidato"));
                }
            }
        }

        for (int r = 0; r < 9; r++) {
            for (int d = 0; d < 9; d++) {
                final int bit = 1 << d;
                int cnt = 0;
                int onlyC = -1;
                for (int c = 0; c < 9; c++) {
                    if (grid[r][c] != null) {
                        continue;
                    }
                    if ((masks[r][c] & bit) != 0) {
                        cnt++;
                        onlyC = c;
                        if (cnt > 1) {
                            break;
                        }
                    }
                }
                if (cnt == 1) {
                    return Optional.of(new SudokuHint(r, onlyC, d + 1, "Único lugar na linha"));
                }
            }
        }

        for (int c = 0; c < 9; c++) {
            for (int d = 0; d < 9; d++) {
                final int bit = 1 << d;
                int cnt = 0;
                int onlyR = -1;
                for (int r = 0; r < 9; r++) {
                    if (grid[r][c] != null) {
                        continue;
                    }
                    if ((masks[r][c] & bit) != 0) {
                        cnt++;
                        onlyR = r;
                        if (cnt > 1) {
                            break;
                        }
                    }
                }
                if (cnt == 1) {
                    return Optional.of(new SudokuHint(onlyR, c, d + 1, "Único lugar na coluna"));
                }
            }
        }

        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                for (int d = 0; d < 9; d++) {
                    final int bit = 1 << d;
                    int cnt = 0;
                    int onlyR = -1;
                    int onlyC = -1;
                    boxScan:
                    for (int r = br; r < br + 3; r++) {
                        for (int c = bc; c < bc + 3; c++) {
                            if (grid[r][c] != null) {
                                continue;
                            }
                            if ((masks[r][c] & bit) != 0) {
                                cnt++;
                                onlyR = r;
                                onlyC = c;
                                if (cnt > 1) {
                                    break boxScan;
                                }
                            }
                        }
                    }
                    if (cnt == 1) {
                        return Optional.of(new SudokuHint(onlyR, onlyC, d + 1, "Único lugar no bloco"));
                    }
                }
            }
        }

        return Optional.empty();
    }
}
