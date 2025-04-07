package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;

public class MatchLeaderboardController {
  @FXML private Label player1Name;
  @FXML private Label player2Name;
  @FXML private Label winnerLabel;
  @FXML private Label totalMovesLabel;
  @FXML private Label durationLabel;
  @FXML private Label player1ScoreLabel;
  @FXML private Label player2ScoreLabel;
  @FXML private TableView<?> matchHistoryTable;
  @FXML private TableColumn<?, ?> moveNumberColumn;
  @FXML private TableColumn<?, ?> playerColumn;
  @FXML private TableColumn<?, ?> moveDetailsColumn;
  @FXML private TableColumn<?, ?> timeColumn;

  @FXML
  public void initialize() {
    // Initialize your controller here
  }

  // Add methods to update the UI elements
  public void updateMatchStats(String p1Name, String p2Name, String winner,
                               int totalMoves, String duration,
                               int p1Score, int p2Score) {
    player1Name.setText(p1Name);
    player2Name.setText(p2Name);
    winnerLabel.setText(winner);
    totalMovesLabel.setText(String.valueOf(totalMoves));
    durationLabel.setText(duration);
    player1ScoreLabel.setText(String.valueOf(p1Score));
    player2ScoreLabel.setText(String.valueOf(p2Score));
  }
}