package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.PropertyValueFactory;

public class MatchLeaderboardController {
  @FXML private Label winnerName;
  @FXML private Label winnerLocation;
  @FXML private Label winnerScore;
  @FXML private Label winnerPoints;
  @FXML private Label round1Score;
  @FXML private Label round2Score;
  @FXML private Label round3Score;
  @FXML private Label round4Score;
  @FXML private ComboBox<String> timeZoneCombo;
  @FXML private Button viewAllRoundsButton;
  @FXML private Button oddsButton;
  @FXML private TableView<PlayerData> playersTable;
  @FXML private TableColumn<PlayerData, String> positionColumn;
  @FXML private TableColumn<PlayerData, String> playerColumn;
  @FXML private TableColumn<PlayerData, Integer> totalColumn;
  @FXML private TableColumn<PlayerData, String> roundsColumn;
  @FXML private TableColumn<PlayerData, Integer> pointsColumn;
  @FXML private TableColumn<PlayerData, Integer> startingColumn;

  @FXML
  public void initialize() {
    setupControls();
    setupTableColumns();
    loadSampleData();
  }

  private void setupControls() {
    timeZoneCombo.setItems(FXCollections.observableArrayList("MDT", "EDT", "PDT"));
    timeZoneCombo.setValue("MDT");

    viewAllRoundsButton.setOnAction(e -> handleViewAllRounds());
    oddsButton.setOnAction(e -> handleOddsToggle());
  }

  private void setupTableColumns() {
    positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
    playerColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
    totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalScore"));
    roundsColumn.setCellValueFactory(new PropertyValueFactory<>("rounds"));
    pointsColumn.setCellValueFactory(new PropertyValueFactory<>("points"));
    startingColumn.setCellValueFactory(new PropertyValueFactory<>("starting"));
  }

  private void loadSampleData() {
    ObservableList<PlayerData> data = FXCollections.observableArrayList(
      new PlayerData("1", "Brian Harman", -9, "66 66 72 75", 500, 83),
      new PlayerData("2", "Ryan Gerard", -6, "73 66 74 69", 300, 64),
      new PlayerData("T3", "Maverick McNealy", -5, "68 72 71 72", 190, 17),
      new PlayerData("T3", "Andrew Novak", -5, "68 70 69 76", 190, 44),
      new PlayerData("T5", "Bud Cauley", -4, "70 72 72 70", 150, 40)
                                                                       );

    playersTable.setItems(data);

    // Update winner section with first player's data
    if (!data.isEmpty()) {
      PlayerData winner = data.get(0);
      winnerName.setText(winner.getPlayerName());
      winnerLocation.setText("UNITED STATES OF AMERICA");
      winnerScore.setText(String.valueOf(winner.getTotalScore()));
      winnerPoints.setText(String.valueOf(winner.getPoints()));

      String[] rounds = winner.getRounds().split(" ");
      if (rounds.length >= 4) {
        round1Score.setText(rounds[0]);
        round2Score.setText(rounds[1]);
        round3Score.setText(rounds[2]);
        round4Score.setText(rounds[3]);
      }
    }
  }

  private void handleViewAllRounds() {
    // Implement view all rounds functionality
  }

  private void handleOddsToggle() {
    boolean isOff = oddsButton.getText().equals("Odds Off");
    oddsButton.setText(isOff ? "Odds On" : "Odds Off");
  }

  // PlayerData class
  public static class PlayerData {
    private final SimpleStringProperty position;
    private final SimpleStringProperty playerName;
    private final SimpleIntegerProperty totalScore;
    private final SimpleStringProperty rounds;
    private final SimpleIntegerProperty points;
    private final SimpleIntegerProperty starting;

    public PlayerData(String position, String playerName, int totalScore,
                      String rounds, int points, int starting) {
      this.position = new SimpleStringProperty(position);
      this.playerName = new SimpleStringProperty(playerName);
      this.totalScore = new SimpleIntegerProperty(totalScore);
      this.rounds = new SimpleStringProperty(rounds);
      this.points = new SimpleIntegerProperty(points);
      this.starting = new SimpleIntegerProperty(starting);
    }

    // Getters and property methods
    public String getPosition() { return position.get(); }
    public String getPlayerName() { return playerName.get(); }
    public int getTotalScore() { return totalScore.get(); }
    public String getRounds() { return rounds.get(); }
    public int getPoints() { return points.get(); }
    public int getStarting() { return starting.get(); }
  }
}