package ru.guu;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class App extends Application {

    private final Game game = new Game();
    private final Label scoreLabel = new Label();
    private final Label collisionsLabel = new Label();

    @Override
    public void start(Stage stage) {
        // игровое поле: игрок и препятствия добавляются один раз
        Pane gamePane = new Pane();
        gamePane.setPrefSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setMinSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setMaxSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setStyle("-fx-background-color: #eeeeee;");
        gamePane.setFocusTraversable(true);

        for (Rectangle obstacle : game.getObstacles()) {
            gamePane.getChildren().add(obstacle);
        }
        gamePane.getChildren().add(game.getPlayer());

        Label rules = new Label("Стрелки - движение. Очко за каждый шаг без столкновения. "
                + "Красный квадрат - столкновение (сброс).");
        rules.setWrapText(true);

        Button restartButton = new Button("Начать заново");
        restartButton.setFocusTraversable(false);
        restartButton.setOnAction(e -> {
            game.reset();
            updateLabels();
            gamePane.requestFocus();   // возвращаем управление
        });

        HBox info = new HBox(20, scoreLabel, collisionsLabel, restartButton);
        VBox root = new VBox(10, rules, info, gamePane);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, Game.WIDTH + 20, Game.HEIGHT + 100);

        // фильтр, чтобы кнопка не перехватывала стрелки
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            game.handleKeyPress(event.getCode());
            updateLabels();
            event.consume();
        });

        updateLabels();
        stage.setTitle("lab15");
        stage.setScene(scene);
        stage.show();
        gamePane.requestFocus();
    }

    private void updateLabels() {
        scoreLabel.setText("Счёт: " + game.getScore());
        collisionsLabel.setText("Столкновений: " + game.getCollisions());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
