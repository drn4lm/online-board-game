package com.omg.gui;

import java.util.Comparator;
import java.util.List;

import com.omg.leaderboard.Connect4Leaderboard;
import com.omg.profile.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

/**
 * Controller for the Connect Four Leaderboard GUI.
 * Displays player rankings and allows sorting by different game statistics.
 * 
 * @version 1.0.0
 */
public class ConnectFourLeaderboardController {

    @FXML
    private AnchorPane mainContainer;

    @FXML
    private ComboBox<String> sortByComboBox;

    @FXML
    private TableView<LeaderboardEntry> leaderboardTable;

    @FXML
    private TableColumn<LeaderboardEntry, Integer> rankColumn;

    @FXML
    private TableColumn<LeaderboardEntry, String> usernameColumn;

    @FXML
    private TableColumn<LeaderboardEntry, String> statColumn;

    private Connect4Leaderboard leaderboard;
    private ObservableList<LeaderboardEntry> leaderboardData = FXCollections.observableArrayList();

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        leaderboard = new Connect4Leaderboard();
        
        // Set up sorting options
        sortByComboBox.setItems(FXCollections.observableArrayList(
            "Games Played", "Wins", "Losses", "Draws", "Win Rate", "Best Win Streak"
        ));
        
        // Set default combo box selection to "Wins"
        sortByComboBox.getSelectionModel().select("Wins");
        
        // Set up table columns
        setupTableColumns("wins");
        
        // Set initial column label for "Wins"
        updateColumnLabels("Wins");
        
        // Add listener for ComboBox selection changes
        sortByComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                handleSort();
            }
        });
        
        // Load initial data
        refreshLeaderboard();
    }

  /**
   * Initialize the columns within the table.
   * @param sSortBy String of sort type for the last column.
   */
  private void setupTableColumns(String sSortBy) {
        // Configure cell factories
        rankColumn.setCellValueFactory(new PropertyValueFactory<>("rank"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

        // Configure last column for selected stat
        statColumn.setCellValueFactory(new PropertyValueFactory<>(sSortBy));

        // Set the table data
        leaderboardTable.setItems(leaderboardData);

        // Prevent user from resizing or moving columns
        rankColumn.setReorderable(false);
        usernameColumn.setReorderable(false);
        statColumn.setReorderable(false);
        rankColumn.setResizable(false);
        usernameColumn.setResizable(false);
        statColumn.setResizable(false);
    }
    
    /**
     * Refreshes the leaderboard data.
     */
    public void refreshLeaderboard() {
        leaderboardData.clear();
        leaderboard.addPlayers();
        updateLeaderboardTable();
    }
    
    /**
     * Updates the leaderboard table with the current data.
     * Creates new LeaderboardEntry from each User in Leaderboard.
     */
    private void updateLeaderboardTable() {
        List<User> rankings = leaderboard.getRankings();
        
        for (int i = 0; i < rankings.size(); i++) {
            User user = rankings.get(i);
            String username = user.getUsername();
            
            LeaderboardEntry entry = new LeaderboardEntry(
                i + 1,
                username,
                leaderboard.getGamesPlayed(username),
                leaderboard.getWins(username),
                leaderboard.getLosses(username),
                leaderboard.getDraws(username),
                leaderboard.getWinRate(username),
                leaderboard.getBestWinStreak(username)
            );
            
            leaderboardData.add(entry);
        }
    }

    /**
     * Handles the sort button click event.
     */
    private void handleSort() {
        String sSortBy = sortByComboBox.getValue();
        
        // Update column labels based on selected sorting criteria
        updateColumnLabels(sSortBy);

        switch (sSortBy) {
            case "Games Played":
                leaderboardData.sort(Comparator.comparingInt(LeaderboardEntry::getGamesPlayed).reversed());
                setupTableColumns("gamesPlayed");
                break;
            case "Wins":
                leaderboardData.sort(Comparator.comparingInt(LeaderboardEntry::getWins).reversed());
                setupTableColumns("wins");
                break;
            case "Losses":
                leaderboardData.sort(Comparator.comparingInt(LeaderboardEntry::getLosses));
                setupTableColumns("losses");
                break;
            case "Draws":
                leaderboardData.sort(Comparator.comparingInt(LeaderboardEntry::getDraws).reversed());
                setupTableColumns("draws");
                break;
            case "Win Rate":
                leaderboardData.sort(Comparator.comparingDouble(LeaderboardEntry::getWinRate).reversed());
                setupTableColumns("winRate");
                break;
            case "Best Win Streak":
                leaderboardData.sort(Comparator.comparingInt(LeaderboardEntry::getWinStreak).reversed());
                setupTableColumns("winStreak");
                break;
        }
        
        // Update ranks after sorting
        for (int i = 0; i < leaderboardData.size(); i++) {
            leaderboardData.get(i).setRank(i + 1);
        }
    }
    
    /**
     * Updates the column labels based on the selected sorting criteria.
     * 
     * @param sSortBy The selected sorting criteria.
     */
    private void updateColumnLabels(String sSortBy) {
        switch (sSortBy) {
            case "Games Played":
                statColumn.setText("Games Played");
                break;
            case "Wins":
                statColumn.setText("Wins");
                break;
            case "Losses":
                statColumn.setText("Losses");
                break;
            case "Draws":
                statColumn.setText("Draws");
                break;
            case "Win Rate":
                statColumn.setText("Win Rate");
                break;
            case "Best Win Streak":
                statColumn.setText("Win Streak");
                break;
        }
    }

    /**
     * Data class for leaderboard entries.
     */
    public static class LeaderboardEntry {
        private int rank;
        private String username;
        private int gamesPlayed;
        private int wins;
        private int losses;
        private int draws;
        private double winRate;
        private int winStreak;
        
        public LeaderboardEntry(int rank, String username, int gamesPlayed, int wins, int losses, 
                               int draws, double winRate, int winStreak) {
            this.rank = rank;
            this.username = username;
            this.gamesPlayed = gamesPlayed;
            this.wins = wins;
            this.losses = losses;
            this.draws = draws;
            this.winRate = winRate;
            this.winStreak = winStreak;
        }
        
        // Getters and setters
        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public int getGamesPlayed() { return gamesPlayed; }
        public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }
        
        public int getWins() { return wins; }
        public void setWins(int wins) { this.wins = wins; }
        
        public int getLosses() { return losses; }
        public void setLosses(int losses) { this.losses = losses; }
        
        public int getDraws() { return draws; }
        public void setDraws(int draws) { this.draws = draws; }
        
        public double getWinRate() { return winRate; }
        public void setWinRate(double winRate) { this.winRate = winRate; }
        
        public int getWinStreak() { return winStreak; }
        public void setWinStreak(int winStreak) { this.winStreak = winStreak; }
    }
} 