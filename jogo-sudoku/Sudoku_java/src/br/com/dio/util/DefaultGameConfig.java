package br.com.dio.util;

import java.util.HashMap;
import java.util.Map;

public final class DefaultGameConfig {

    private DefaultGameConfig() {}

    /**
     * Formato do Map:
     * - chave: "linha,coluna" (ex.: "0,0")
     * - valor: "expected,fixed" (ex.: "5,true")
     *
     * expected = valor correto (solução) para a posição
     * fixed = se a posição já começa preenchida (dica)
     */
    public static Map<String, String> create() {
        return createEasy();
    }

    public static Map<String, String> createEasy() {
        final int[][] solution = new int[][]{
                {5,3,4,6,7,8,9,1,2},
                {6,7,2,1,9,5,3,4,8},
                {1,9,8,3,4,2,5,6,7},
                {8,5,9,7,6,1,4,2,3},
                {4,2,6,8,5,3,7,9,1},
                {7,1,3,9,2,4,8,5,6},
                {9,6,1,5,3,7,2,8,4},
                {2,8,7,4,1,9,6,3,5},
                {3,4,5,2,8,6,1,7,9}
        };

        // 0 = vazio (não fixo). Qualquer número != 0 vira uma dica (fixo).
        final int[][] puzzle = new int[][]{
                {5,3,0,0,7,0,0,0,0},
                {6,0,0,1,9,5,0,0,0},
                {0,9,8,0,0,0,0,6,0},
                {8,0,0,0,6,0,0,0,3},
                {4,0,0,8,0,3,0,0,1},
                {7,0,0,0,2,0,0,0,6},
                {0,6,0,0,0,0,2,8,0},
                {0,0,0,4,1,9,0,0,5},
                {0,0,0,0,8,0,0,7,9}
        };

        return build(solution, puzzle);
    }

    public static Map<String, String> createMedium() {
        final int[][] solution = new int[][]{
                {5,3,4,6,7,8,9,1,2},
                {6,7,2,1,9,5,3,4,8},
                {1,9,8,3,4,2,5,6,7},
                {8,5,9,7,6,1,4,2,3},
                {4,2,6,8,5,3,7,9,1},
                {7,1,3,9,2,4,8,5,6},
                {9,6,1,5,3,7,2,8,4},
                {2,8,7,4,1,9,6,3,5},
                {3,4,5,2,8,6,1,7,9}
        };

        final int[][] puzzle = new int[][]{
                {5,0,0,0,7,0,0,0,2},
                {0,7,0,1,0,0,0,4,0},
                {0,0,8,0,0,2,0,0,0},
                {8,0,0,0,6,0,4,0,0},
                {0,2,0,8,0,3,0,9,0},
                {0,0,3,0,2,0,0,0,6},
                {0,0,0,5,0,0,2,0,0},
                {0,8,0,0,0,9,0,3,0},
                {3,0,0,0,8,0,0,0,9}
        };

        return build(solution, puzzle);
    }

    public static Map<String, String> createHard() {
        final int[][] solution = new int[][]{
                {5,3,4,6,7,8,9,1,2},
                {6,7,2,1,9,5,3,4,8},
                {1,9,8,3,4,2,5,6,7},
                {8,5,9,7,6,1,4,2,3},
                {4,2,6,8,5,3,7,9,1},
                {7,1,3,9,2,4,8,5,6},
                {9,6,1,5,3,7,2,8,4},
                {2,8,7,4,1,9,6,3,5},
                {3,4,5,2,8,6,1,7,9}
        };

        final int[][] puzzle = new int[][]{
                {0,0,0,0,7,0,0,0,0},
                {6,0,0,0,0,5,0,0,0},
                {0,9,0,0,0,0,5,0,0},
                {0,0,9,7,0,0,0,0,3},
                {0,0,0,0,0,0,0,0,0},
                {7,0,0,0,0,4,8,0,0},
                {0,0,1,0,0,0,0,8,0},
                {0,0,0,4,0,0,0,0,5},
                {0,0,0,0,8,0,0,0,0}
        };

        return build(solution, puzzle);
    }

    private static Map<String, String> build(final int[][] solution, final int[][] puzzle) {
        final var config = new HashMap<String, String>(81);
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                final boolean fixed = puzzle[row][col] != 0;
                final int expected = solution[row][col];
                config.put("%s,%s".formatted(row, col), "%s,%s".formatted(expected, fixed));
            }
        }
        return Map.copyOf(config);
    }
}

