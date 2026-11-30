package ru.guu;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    public static final int WIDTH = 400;
    public static final int HEIGHT = 400;
    public static final int RECT_SIZE = 30;
    private static final int STEP = 10;
    private static final int OBSTACLE_COUNT = 6;
    private static final int MAX_TRIES = 100;

    // стартовая позиция игрока (центр поля)
    private final double startX = (WIDTH - RECT_SIZE) / 2.0;
    private final double startY = (HEIGHT - RECT_SIZE) / 2.0;

    private double rectX = startX;
    private double rectY = startY;

    private final Rectangle player = new Rectangle(startX, startY, RECT_SIZE, RECT_SIZE);
    private final List<Rectangle> obstacles = new ArrayList<>();

    private int score = 0;       // счёт партии
    private int collisions = 0;  // столкновения за весь сеанс

    public Game() {
        player.setFill(Color.BLUE);
        createObstacles();
    }

    // препятствия создаются один раз, при reset они не добавляются заново
    private void createObstacles() {
        Random random = new Random();
        Rectangle startArea = new Rectangle(startX, startY, RECT_SIZE, RECT_SIZE);

        for (int i = 0; i < OBSTACLE_COUNT; i++) {
            for (int attempt = 0; attempt < MAX_TRIES; attempt++) {
                double x = random.nextInt(WIDTH - RECT_SIZE + 1);
                double y = random.nextInt(HEIGHT - RECT_SIZE + 1);
                Rectangle obstacle = new Rectangle(x, y, RECT_SIZE, RECT_SIZE);

                // не ставим на стартовую позицию игрока
                if (!obstacle.getBoundsInParent().intersects(startArea.getBoundsInParent())) {
                    obstacle.setFill(Color.RED);
                    obstacles.add(obstacle);
                    break;
                }
            }
        }
    }

    public Rectangle getPlayer() {
        return player;
    }

    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    public int getScore() {
        return score;
    }

    public int getCollisions() {
        return collisions;
    }

    public void handleKeyPress(KeyCode keyCode) {
        double newX = rectX;
        double newY = rectY;

        if (keyCode == KeyCode.LEFT) {
            newX = rectX - STEP;
        } else if (keyCode == KeyCode.RIGHT) {
            newX = rectX + STEP;
        } else if (keyCode == KeyCode.UP) {
            newY = rectY - STEP;
        } else if (keyCode == KeyCode.DOWN) {
            newY = rectY + STEP;
        } else {
            return;
        }

        // границы поля: от 0 до размера сцены минус размер игрока
        newX = Math.max(0, Math.min(newX, WIDTH - RECT_SIZE));
        newY = Math.max(0, Math.min(newY, HEIGHT - RECT_SIZE));

        // упёрлись в стену, позиция не изменилась - очко не даём
        if (newX == rectX && newY == rectY) {
            return;
        }

        rectX = newX;
        rectY = newY;
        player.setX(rectX);
        player.setY(rectY);

        if (hasCollision()) {
            collisions++;   // ровно +1 за столкновение
            reset();        // игрок в начало, счёт партии в 0
        } else {
            score++;
        }
    }

    private boolean hasCollision() {
        for (Rectangle obstacle : obstacles) {
            if (player.getBoundsInParent().intersects(obstacle.getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    // сбрасывает партию; число столкновений не трогает
    public void reset() {
        rectX = startX;
        rectY = startY;
        player.setX(startX);
        player.setY(startY);
        score = 0;
    }
}
