package com.example.lab2gameball;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class GameController {

    @FXML private Pane gamePane;
    @FXML private Circle ball;
    @FXML private Label scoreLabel;
    @FXML private Label statusLabel;
    @FXML private Label speedLabel;
    @FXML private Label timeLabel;
    @FXML private Label gameOverLabel;
    @FXML private Button restartButton;
    @FXML private ComboBox<Integer> timeConfigCombo;
    @FXML private ComboBox<String> speedConfigCombo;

    private final GameModel gameModel = new GameModel();

    private final DoubleProperty ballXProp = new SimpleDoubleProperty();
    private final DoubleProperty ballYProp = new SimpleDoubleProperty();
    private final IntegerProperty scoreProp = new SimpleIntegerProperty();
    private final DoubleProperty speedProp = new SimpleDoubleProperty();
    private final BooleanProperty activeProp = new SimpleBooleanProperty();
    private final IntegerProperty timeProp = new SimpleIntegerProperty();
    private final BooleanProperty overProp = new SimpleBooleanProperty();

    public void initialize() {
        timeConfigCombo.setItems(FXCollections.observableArrayList(30, 60, 90));
        timeConfigCombo.setValue(60);
        setupComboBoxStyle(timeConfigCombo);

        speedConfigCombo.setItems(FXCollections.observableArrayList("Легко", "Нормально", "Хард"));
        speedConfigCombo.setValue("Нормально");
        setupComboBoxStyle(speedConfigCombo);

        ball.centerXProperty().bind(ballXProp);
        ball.centerYProperty().bind(ballYProp);
        ball.setRadius(gameModel.getRadius());

        scoreLabel.textProperty().bind(Bindings.concat("Счет: ", scoreProp));
        timeLabel.textProperty().bind(Bindings.concat("Время: ", timeProp, " с"));

        speedLabel.textProperty().bind(Bindings.createStringBinding(
                () -> String.format("Скорость: %.0f%%", speedProp.get()), speedProp
        ));

        statusLabel.textProperty().bind(Bindings.createStringBinding(
                () -> overProp.get() ? "Статус: Окончена" :
                        (activeProp.get() ? "Статус: Активна" : "Статус: Пауза"),
                activeProp, overProp
        ));

        gameOverLabel.visibleProperty().bind(overProp);

        gameModel.ballColorRGBProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> updateBallColor(newVal.intValue()));
        });

        startSyncTimer();
        updateBallColor(gameModel.ballColorRGBProperty().get());
    }

    private <T> void setupComboBoxStyle(ComboBox<T> comboBox) {
        comboBox.setStyle("-fx-background-color: #1a1a24; -fx-text-fill: white; -fx-font-weight: bold;");

        comboBox.setCellFactory(lv -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: white; -fx-background-color: #1a1a24; -fx-font-weight: bold;");
                }
            }
        });

        comboBox.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                }
            }
        });
    }

    private void startSyncTimer() {
        java.util.Timer syncTimer = new java.util.Timer("SyncTimer", true);
        syncTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    ballXProp.set(gameModel.ballXProperty().get());
                    ballYProp.set(gameModel.ballYProperty().get());
                    scoreProp.set(gameModel.scoreProperty().get());
                    speedProp.set(gameModel.speedDisplayProperty().get());
                    activeProp.set(gameModel.gameActiveProperty().get());
                    timeProp.set(gameModel.timeLeftProperty().get());
                    overProp.set(gameModel.gameOverProperty().get());
                });
            }
        }, 0, 15);
    }

    private void updateBallColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        ball.setFill(Color.rgb(r, g, b));
    }

    @FXML
    private void handleBallClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            gameModel.togglePause();
            event.consume();
            return;
        }

        if (gameModel.gameActiveProperty().get() && !gameModel.gameOverProperty().get()) {
            double dx = event.getX() - ball.getCenterX();
            double dy = event.getY() - ball.getCenterY();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= ball.getRadius()) {
                gameModel.handleMouseClick();
            }
        }
    }

    @FXML
    private void handlePaneClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            gameModel.togglePause();
        }
    }

    @FXML
    private void handleMouseMoved(MouseEvent event) {
        gameModel.checkMouseProximity(event.getX(), event.getY());
    }

    @FXML
    private void handleRestart() {
        int time = timeConfigCombo.getValue();
        double speed = 3.0;
        if ("Легко".equals(speedConfigCombo.getValue())) speed = 1.5;
        if ("Хард".equals(speedConfigCombo.getValue())) speed = 5.0;

        gameModel.restartGame(time, speed);
    }
}
