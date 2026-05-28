package br.com.dio.ui.app;

import br.com.dio.ui.app.screens.AboutScreen;
import br.com.dio.ui.app.screens.DifficultyScreen;
import br.com.dio.ui.app.screens.GameScreen;
import br.com.dio.ui.app.screens.HomeScreen;

import javax.swing.*;
import java.awt.*;

public class SudokuApp implements Navigation {

    private static final String HOME = "HOME";
    private static final String ABOUT = "ABOUT";
    private static final String DIFFICULTY = "DIFFICULTY";
    private static final String GAME = "GAME";

    private final JFrame frame = new JFrame("Sudoku");
    private final JPanel root = new JPanel(new CardLayout());

    private final HomeScreen home = new HomeScreen(this);
    private final AboutScreen about = new AboutScreen(this);
    private final DifficultyScreen difficulty = new DifficultyScreen(this);
    private final GameScreen game = new GameScreen(this);

    public void start() {
        SwingUtilities.invokeLater(() -> {
            root.add(home, HOME);
            root.add(about, ABOUT);
            root.add(difficulty, DIFFICULTY);
            root.add(game, GAME);

            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(root);
            frame.setMinimumSize(new Dimension(660, 760));
            frame.setSize(new Dimension(760, 860));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            showHome();
        });
    }

    @Override
    public void showHome() {
        show(HOME);
    }

    @Override
    public void showAbout() {
        show(ABOUT);
    }

    @Override
    public void showDifficulty() {
        show(DIFFICULTY);
    }

    @Override
    public void startGame(final Difficulty difficulty) {
        game.startNewGame(difficulty);
        show(GAME);
    }

    private void show(final String key) {
        var layout = (CardLayout) root.getLayout();
        layout.show(root, key);
        root.revalidate();
        root.repaint();
    }
}

