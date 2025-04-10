package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.TimeZone;

public class MatchLeaderboardController {
  @FXML private Label winnerName;
  @FXML private Label winnerLocation;
  @FXML private Label winnerScore;
  @FXML private Label winnerPoints;
  @FXML private Label round1Score;
  @FXML private Label round2Score;
  @FXML private Label round3Score;
  @FXML private Label round4Score;
  @FXML private TableView<PlayerData> playersTable;
  @FXML private TableColumn<PlayerData, String> playerColumn;
  @FXML private TableColumn<PlayerData, Integer> totalColumn;
  @FXML private TableColumn<PlayerData, String> roundsColumn;
  @FXML private TableColumn<PlayerData, Integer> pointsColumn;
  @FXML private TableColumn<PlayerData, Integer> startingColumn;
  @FXML private ComboBox<String> timezoneComboBox;

  @FXML
  public void initialize() {
    setupTableColumns();
    setupTimezoneComboBox();
    // Load empty state initially
    clearLeaderboard();
  }

  private void setupTableColumns() {
    playerColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
    totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalScore"));
    roundsColumn.setCellValueFactory(new PropertyValueFactory<>("rounds"));
    pointsColumn.setCellValueFactory(new PropertyValueFactory<>("points"));
    startingColumn.setCellValueFactory(new PropertyValueFactory<>("starting"));
  }

  private void setupTimezoneComboBox() {
    ObservableList<String> timezones = FXCollections.observableArrayList(
      "UTC",
      "America/New_York",
      "America/Chicago",
      "America/Denver",
      "America/Los_Angeles",
      "Europe/London",
      "Asia/Tokyo"
                                                                        );
    timezoneComboBox.setItems(timezones);
    timezoneComboBox.setValue("UTC");
  }

  @FXML
  private void handleTimezoneChange() {
    String selectedTimezone = timezoneComboBox.getValue();
    if (selectedTimezone != null) {
      // Will implement timezone conversion later
      System.out.println("Selected timezone: " + selectedTimezone);
    }
  }

  // Method to update the leaderboard with new player data
  public void updateLeaderboard(String playerName, int score, String rounds, int points, int startingPosition) {
    PlayerData playerData = new PlayerData(
      playerName,
      score,
      rounds,
      points,
      startingPosition
    );

    // Add to table
    playersTable.getItems().add(playerData);

    // Update winner section if this is the first player or has the highest score
    if (playersTable.getItems().size() == 1 || score > Integer.parseInt(winnerScore.getText())) {
      winnerName.setText(playerName);
      winnerScore.setText(String.valueOf(score));
      winnerPoints.setText(String.valueOf(points));

      String[] roundScores = rounds.split(" ");
      if (roundScores.length >= 4) {
        round1Score.setText(roundScores[0]);
        round2Score.setText(roundScores[1]);
        round3Score.setText(roundScores[2]);
        round4Score.setText(roundScores[3]);
      }
    }
  }

  private void clearLeaderboard() {
    playersTable.getItems().clear();
    winnerName.setText("Waiting for players...");
    winnerLocation.setText("");
    winnerScore.setText("0");
    winnerPoints.setText("0");
    round1Score.setText("-");
    round2Score.setText("-");
    round3Score.setText("-");
    round4Score.setText("-");
  }

  // Method to add a test player (for development/testing)
  public void addTestPlayer() {
    updateLeaderboard(
      "Test Player",
      100,
      "25 25 25 25",
      500,
      1
                     );
  }

  // PlayerData class
  public static class PlayerData {
    private final SimpleStringProperty playerName;
    private final SimpleIntegerProperty totalScore;
    private final SimpleStringProperty rounds;
    private final SimpleIntegerProperty points;
    private final SimpleIntegerProperty starting;

    public PlayerData(String playerName, int totalScore,
                      String rounds, int points, int starting) {
      this.playerName = new SimpleStringProperty(playerName);
      this.totalScore = new SimpleIntegerProperty(totalScore);
      this.rounds = new SimpleStringProperty(rounds);
      this.points = new SimpleIntegerProperty(points);
      this.starting = new SimpleIntegerProperty(starting);
    }

    // Getters
    public String getPlayerName() { return playerName.get(); }
    public int getTotalScore() { return totalScore.get(); }
    public String getRounds() { return rounds.get(); }
    public int getPoints() { return points.get(); }
    public int getStarting() { return starting.get(); }

    // Property getters
    public SimpleStringProperty playerNameProperty() { return playerName; }
    public SimpleIntegerProperty totalScoreProperty() { return totalScore; }
    public SimpleStringProperty roundsProperty() { return rounds; }
    public SimpleIntegerProperty pointsProperty() { return points; }
    public SimpleIntegerProperty startingProperty() { return starting; }
  }
}