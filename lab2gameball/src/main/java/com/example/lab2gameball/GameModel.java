package com.example.lab2gameball;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class GameModel {
    private final IntegerProperty scoreProperty = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActiveProperty = new SimpleBooleanProperty(true);
    private final IntegerProperty ballSpeedProperty = new SimpleIntegerProperty(20);
    private final DoubleProperty ballXProperty = new SimpleDoubleProperty(400);
    private final DoubleProperty ballYProperty = new SimpleDoubleProperty(250);
    private final DoubleProperty speedDisplayProperty = new SimpleDoubleProperty(100.0);
    private final IntegerProperty timeLeftProperty = new SimpleIntegerProperty(60);
    private final BooleanProperty gameOverProperty = new SimpleBooleanProperty(false);
    private final IntegerProperty ballColorRGBProperty = new SimpleIntegerProperty(-65536);

    private double speedX = 3.0;
    private double speedY = 3.0;
    private double baseSpeed = 3.0;
    private int hits = 0;
    private final double radius = 30.0;

    private Timer gameTimer;
    private Timer countdownTimer;
    private final Random random = new Random();

    public GameModel() {
        startGameTimer();
        startCountdownTimer();
    }

    public IntegerProperty scoreProperty() { return scoreProperty; }
    public BooleanProperty gameActiveProperty() { return gameActiveProperty; }
    public IntegerProperty ballSpeedProperty() { return ballSpeedProperty; }
    public DoubleProperty ballXProperty() { return ballXProperty; }
    public DoubleProperty ballYProperty() { return ballYProperty; }
    public DoubleProperty speedDisplayProperty() { return speedDisplayProperty; }
    public IntegerProperty timeLeftProperty() { return timeLeftProperty; }
    public BooleanProperty gameOverProperty() { return gameOverProperty; }
    public IntegerProperty ballColorRGBProperty() { return ballColorRGBProperty; }
    public double getRadius() { return radius; }

    private void startGameTimer() {
        gameTimer = new Timer("GameTimer", true);
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (gameActiveProperty.get() && !gameOverProperty.get()) {
                    moveBallRandomly();
                }
            }
        }, 0, ballSpeedProperty.get());
    }

    private void startCountdownTimer() {
        countdownTimer = new Timer("CountdownTimer", true);
        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (gameActiveProperty.get() && !gameOverProperty.get()) {
                    int nextTime = timeLeftProperty.get() - 1;
                    timeLeftProperty.set(nextTime);
                    if (nextTime <= 0) {
                        gameOverProperty.set(true);
                        gameActiveProperty.set(false);
                        cancelTimers();
                    }
                }
            }
        }, 1000, 1000);
    }

    private void moveBallRandomly() {
        double nextX = ballXProperty.get() + speedX;
        double nextY = ballYProperty.get() + speedY;

        if (nextX - radius < 0 || nextX + radius > 800) {
            speedX = -speedX;
        }
        if (nextY - radius < 0 || nextY + radius > 500) {
            speedY = -speedY;
        }

        ballXProperty.set(ballXProperty.get() + speedX);
        ballYProperty.set(ballYProperty.get() + speedY);
    }

    public void handleMouseClick() {
        if (!gameActiveProperty.get() || gameOverProperty.get()) return;

        scoreProperty.set(scoreProperty.get() + 1);
        hits++;

        if (hits % 5 == 0) {
            baseSpeed *= 1.1;
            speedDisplayProperty.set(speedDisplayProperty.get() * 1.1);
            speedX = Math.signum(speedX) * baseSpeed;
            speedY = Math.signum(speedY) * baseSpeed;
        }

        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        ballColorRGBProperty.set((r << 16) | (g << 8) | b);

        moveBallToRandomPosition();
    }

    public void moveBallToRandomPosition() {
        ballXProperty.set(radius + random.nextDouble() * (800 - 2 * radius));
        ballYProperty.set(radius + random.nextDouble() * (500 - 2 * radius));
    }

    public void checkMouseProximity(double mouseX, double mouseY) {
        if (!gameActiveProperty.get() || gameOverProperty.get()) return;

        double dx = ballXProperty.get() - mouseX;
        double dy = ballYProperty.get() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 100 && distance > 0) {
            speedX = (dx / distance) * baseSpeed * 1.5;
            speedY = (dy / distance) * baseSpeed * 1.5;
        }
    }

    public void togglePause() {
        if (gameOverProperty.get()) return;
        gameActiveProperty.set(!gameActiveProperty.get());
    }

    public void restartGame(int customTime, double customSpeed) {
        cancelTimers();
        scoreProperty.set(0);
        hits = 0;
        baseSpeed = customSpeed;
        speedDisplayProperty.set(100.0);
        speedX = customSpeed;
        speedY = customSpeed;
        ballColorRGBProperty.set(-65536);
        timeLeftProperty.set(customTime);
        gameOverProperty.set(false);
        moveBallToRandomPosition();
        gameActiveProperty.set(true);
        startGameTimer();
        startCountdownTimer();
    }

    private void cancelTimers() {
        if (gameTimer != null) gameTimer.cancel();
        if (countdownTimer != null) countdownTimer.cancel();
    }
}
