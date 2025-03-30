package com.omg.gui;

import javafx.animation.Animation;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseDragEvent;
import javafx.scene.layout.VBox;
import java.util.Objects;
import javafx.util.Duration;
import com.omg.gui.GUIUtils;
import javafx.animation.KeyFrame;
public class HomepageController {

  private static final double NORMAL_HEIGHT = 100;
  private static final double SCALED_HEIGHT = 200;
  private static final double ANIMATION_DURATION = 300;

  @FXML
  private Button chessGamepageButton;

  @FXML
  private Button connectFourGamepageButton;

  @FXML
  private VBox gameCardChess;

  @FXML
  private VBox gameCardConnectFour;

  @FXML
  private VBox gameCardTictactoe;

  @FXML
  private Button tictactoeGamepageButton;

  @FXML
  public void initialize() {
    setupHoverEffect(gameCardChess);
    setupHoverEffect(gameCardConnectFour);
    setupHoverEffect(gameCardTictactoe);
  }

  private void setupHoverEffect(VBox vbox) {
    vbox.setOnMouseEntered(e -> animateVBox(vbox, vbox.getHeight(), SCALED_HEIGHT));
    vbox.setOnMouseExited(e -> animateVBox(vbox, vbox.getHeight(), NORMAL_HEIGHT));
  }

  private void animateVBox(VBox vbox, double startHeight, double targetHeight) {
    Timeline timeline  = new Timeline();
    final double startTime = System.nanoTime();
    final double durationSeconds = ANIMATION_DURATION / 1000.0;

    timeline.getKeyFrames().add(new KeyFrame(Duration.millis(16), event -> {
      double elapsedTime = (System.nanoTime() - startTime) / 1_000_000_000.0;
      double t = elapsedTime / durationSeconds;
      if (t > 1) {
        timeline.stop();
        vbox.setPrefHeight(targetHeight);
        return;
      }
      double smoothedT = GUIUtils.smoothStep(0, 1, t);
      double newHeight = startHeight + (targetHeight - startHeight) * smoothedT;
      Platform.runLater(() -> vbox.setPrefHeight(newHeight));
    }));

    timeline.setCycleCount(Animation.INDEFINITE);
    timeline.play();
  }
}
