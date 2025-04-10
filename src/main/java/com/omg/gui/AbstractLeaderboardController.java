package com.omg.gui;

import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public abstract class AbstractLeaderboardController {
    @FXML protected VBox leaderboardContainer;
    @FXML protected TableView<PlayerStats> leaderboardTable;
    @FXML protected TableColumn<PlayerStats, Integer> rankColumn;
    @FXML protected TableColumn<PlayerStats, String> playerColumn;
    @FXML protected TableColumn<PlayerStats, Integer> winsColumn;
    @FXML protected TableColumn<PlayerStats, Integer> lossesColumn;
    @FXML protected TableColumn<PlayerStats, Integer> drawsColumn;
    @FXML protected TableColumn<PlayerStats, String> winRateColumn;
    @FXML protected Button refreshButton;
    @FXML protected Button queueButton;

    protected final ObservableList<PlayerStats> playerStats = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        refreshLeaderboard();
    }

    protected void setupTableColumns() {
        rankColumn.setCellValueFactory(new PropertyValueFactory<>("rank"));
        playerColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        winsColumn.setCellValueFactory(new PropertyValueFactory<>("wins"));
        lossesColumn.setCellValueFactory(new PropertyValueFactory<>("losses"));
        drawsColumn.setCellValueFactory(new PropertyValueFactory<>("draws"));
        winRateColumn.setCellValueFactory(new PropertyValueFactory<>("winRate"));
        
        leaderboardTable.setItems(playerStats);
    }

    @FXML
    protected void refreshLeaderboard() {
        playerStats.clear();
        Optional<User> currentUser = ServiceProvider.getInstance().getService(UserService.class).getUser();
        
        if (currentUser.isEmpty()) {
            showError("Error", "You must be logged in to view the leaderboard");
            return;
        }

        List<User> users = getUsersForLeaderboard();
        users.sort((u1, u2) -> Integer.compare(getWins(u2), getWins(u1)));

        int rank = 1;
        for (User user : users) {
            int wins = getWins(user);
            int losses = getLosses(user);
            int draws = getDraws(user);
            String winRate = String.format("%.1f%%", calculateWinRate(wins, losses, draws));
            
            playerStats.add(new PlayerStats(
                rank++,
                user.getUsername(),
                wins,
                losses,
                draws,
                winRate
            ));
        }
    }

    public abstract List<User> getUsersForLeaderboard();
    public abstract int getWins(User user);
    public abstract int getLosses(User user);
    public abstract int getDraws(User user);
    public abstract void joinQueue();

    protected double calculateWinRate(int wins, int losses, int draws) {
        int totalGames = wins + losses + draws;
        if (totalGames == 0) return 0.0;
        return (wins * 100.0) / totalGames;
    }

    protected void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class PlayerStats {
        private final int rank;
        private final String playerName;
        private final int wins;
        private final int losses;
        private final int draws;
        private final String winRate;

        public PlayerStats(int rank, String playerName, int wins, int losses, int draws, String winRate) {
            this.rank = rank;
            this.playerName = playerName;
            this.wins = wins;
            this.losses = losses;
            this.draws = draws;
            this.winRate = winRate;
        }

        public int getRank() { return rank; }
        public String getPlayerName() { return playerName; }
        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public int getDraws() { return draws; }
        public String getWinRate() { return winRate; }
    }
} 