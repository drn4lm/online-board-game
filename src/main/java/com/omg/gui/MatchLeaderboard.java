package com.omg.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class MatchLeaderboard extends Application {
  private MatchLeaderboardController controller;

  @Override
  public void start(Stage stage) {
    // Create the controller
    controller = new MatchLeaderboardController();

    // Create main container
    VBox root = new VBox(20);
    root.setPadding(new Insets(20));
    root.setStyle("-fx-background-color: #1A1A1A;");

    // Create title
    Label titleLabel = new Label("Match Leaderboard");
    titleLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white; -fx-font-weight: bold;");

    // Create player info grid
    GridPane playerGrid = new GridPane();
    playerGrid.setHgap(10);
    playerGrid.setVgap(10);
    playerGrid.setStyle("-fx-text-fill: white;");

    // Add player information
    controller.player1Name = new Label("Player 1");
    controller.player2Name = new Label("Player 2");
    controller.winnerLabel = new Label("TBD");
    controller.totalMovesLabel = new Label("0");
    controller.durationLabel = new Label("00:00");
    controller.player1ScoreLabel = new Label("0");
    controller.player2ScoreLabel = new Label("0");

    // Style all labels
    String labelStyle = "-fx-text-fill: white;";
    controller.player1Name.setStyle(labelStyle);
    controller.player2Name.setStyle(labelStyle);
    controller.winnerLabel.setStyle(labelStyle);
    controller.totalMovesLabel.setStyle(labelStyle);
    controller.durationLabel.setStyle(labelStyle);
    controller.player1ScoreLabel.setStyle(labelStyle);
    controller.player2ScoreLabel.setStyle(labelStyle);

    // Add components to the grid
    playerGrid.add(new Label("Player 1:"), 0, 0);
    playerGrid.add(controller.player1Name, 1, 0);
    playerGrid.add(new Label("Score:"), 2, 0);
    playerGrid.add(controller.player1ScoreLabel, 3, 0);

    playerGrid.add(new Label("Player 2:"), 0, 1);
    playerGrid.add(controller.player2Name, 1, 1);
    playerGrid.add(new Label("Score:"), 2, 1);
    playerGrid.add(controller.player2ScoreLabel, 3, 1);

    playerGrid.add(new Label("Winner:"), 0, 2);
    playerGrid.add(controller.winnerLabel, 1, 2);

    // Create stats box
    HBox statsBox = new HBox(20);
    statsBox.setAlignment(Pos.CENTER);

    VBox movesBox = new VBox(5);
    movesBox.setAlignment(Pos.CENTER);
    Label movesLabel = new Label("Total Moves");
    movesLabel.setStyle(labelStyle);
    movesBox.getChildren().addAll(movesLabel, controller.totalMovesLabel);

    VBox timeBox = new VBox(5);
    timeBox.setAlignment(Pos.CENTER);
    Label timeLabel = new Label("Duration");
    timeLabel.setStyle(labelStyle);
    timeBox.getChildren().addAll(timeLabel, controller.durationLabel);

    statsBox.getChildren().addAll(movesBox, timeBox);

    // Add all components to root
    root.getChildren().addAll(titleLabel, playerGrid, statsBox);

    // Create scene
    Scene scene = new Scene(root, 400, 300);

    // Set stage
    stage.setTitle("Match Leaderboard");
    stage.setScene(scene);
    stage.show();

    // Test update (you can remove this later)
    controller.updateMatchStats("John", "Alice", "John", 15, "2:30", 3, 1);
  }

  public static void main(String[] args) {
    launch(args);
  }
}
