package com.omg.gui;

import com.omg.log.Log;
import com.omg.matchmaking.MatchmakingService;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.usermanagement.ProfileService;
import com.omg.types.Result;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class ConnectFourLeaderboardController extends AbstractLeaderboardController {
  @FXML private VBox leaderboardContainer;
  @FXML private TableView<PlayerStats> leaderboardTable;
  @FXML private TableColumn<PlayerStats, Integer> rankColumn;
  @FXML private TableColumn<PlayerStats, String> playerColumn;
  @FXML private TableColumn<PlayerStats, Integer> winsColumn;
  @FXML private TableColumn<PlayerStats, Integer> lossesColumn;
  @FXML private TableColumn<PlayerStats, Integer> drawsColumn;
  @FXML private TableColumn<PlayerStats, String> winRateColumn;
  @FXML
  private BorderPane mainPane;

  @FXML
  private VBox currentPage;
  @FXML private Button refreshButton;
  @FXML private Button queueButton;

  private final ObservableList<PlayerStats> playerStats = FXCollections.observableArrayList();
  private final MatchmakingService matchmakingService = new MatchmakingService();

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

  @Override
  public List<User> getUsersForLeaderboard() {
    List<User> users = new ArrayList<>();
    Optional<User> currentUser = ServiceProvider.getInstance().getService(UserService.class).getUser();

    if (currentUser.isPresent()) {
      User user = currentUser.get();
      users.add(user);

      // Add friends
      for (String friendUsername : user.getFriendUsernames()) {
        Result<User> friendResult = ProfileService.findByUsername(friendUsername);
        if (friendResult.succeeded() && friendResult.getValue().isPresent()) {
          users.add(friendResult.getValue().get());
        }
      }
    }

    return users;
  }

  @Override
  public int getWins(User user) {
    return user.getGameStats().getConnect4Wins();
  }

  @Override
  public int getLosses(User user) {
    return user.getGameStats().getConnect4Losses();
  }

  @Override
  public int getDraws(User user) {
    return user.getGameStats().getConnect4Draws();
  }

  @Override
  public void joinQueue() {
    Optional<User> currentUser = ServiceProvider.getInstance().getService(UserService.class).getUser();

    if (currentUser.isEmpty()) {
      showError("Error", "You must be logged in to join the queue");
      return;
    }

    User user = currentUser.get();
    try {
      // Check if user is already in a queue
      if (matchmakingService.isUserInQueue(user)) {
        showError("Queue Error", "You are already in a queue");
        return;
      }

      // Add to Connect 4 queue
      var result = matchmakingService.addToQueue(user, MatchmakingService.GameType.CONNECT_FOUR);
      if (result.failed()) {
        showError("Queue Error", result.getErrorMessage());
      } else {
        showInfo("Queue Status", "Successfully joined the Connect Four queue");
      }
    } catch (Exception e) {
      showError("Error", "Failed to join queue: " + e.getMessage());
    }
  }

  private double calculateWinRate(User user) {
    int wins = user.getGameStats().getConnect4Wins();
    int losses = user.getGameStats().getConnect4Losses();
    int draws = user.getGameStats().getConnect4Draws();
    int totalGames = wins + losses + draws;
    return totalGames > 0 ? (double) wins / totalGames * 100 : 0;
  }

  @FXML
  private void backToGamePage(ActionEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("ConnectFourGamepage.fxml"));
      VBox newPage = loader.load();

      ConnectFourGamepageController connectFourGamepageController = loader.getController();
      connectFourGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }
  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}