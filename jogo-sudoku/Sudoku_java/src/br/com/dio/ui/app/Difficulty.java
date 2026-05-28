package br.com.dio.ui.app;

public enum Difficulty {
    EASY("Fácil"),
    MEDIUM("Médio"),
    HARD("Difícil");

    private final String label;

    Difficulty(final String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

