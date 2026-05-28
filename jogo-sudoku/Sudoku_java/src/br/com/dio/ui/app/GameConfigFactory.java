package br.com.dio.ui.app;

import java.util.Map;

import static br.com.dio.util.DefaultGameConfig.*;

public final class GameConfigFactory {

    private GameConfigFactory() {}

    public static Map<String, String> forDifficulty(final Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> createEasy();
            case MEDIUM -> createMedium();
            case HARD -> createHard();
        };
    }
}

