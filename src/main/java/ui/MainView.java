package ui;

import domain.Game;

import javax.swing.*;
import java.util.Objects;
import java.util.ResourceBundle;

public final class MainView extends JPanel {
    private static final long serialVersionUID = 1L;

    public MainView(ResourceBundle messages, Game game) {
        Objects.requireNonNull(
                messages, "messages must not be null");
        Objects.requireNonNull(
                game, "game must not be null");
    }
}
