package com.omg.gui;


import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

public class ProfileController
{
  @FXML private VBox       currentPage;
  @FXML private BorderPane mainPane;

  @FXML private ImageView profileIcon;
  @FXML private Label     usernameDisplay;
  @FXML private Label     playerLevel;
  @FXML private Label     playerXP;

  @FXML private Label     total_games_played;
  @FXML private Label     total_wins;
  @FXML private Label     total_draws;
  @FXML private Label     total_losses;
  @FXML private Label     total_best_win_streak;
  @FXML private Label     total_avg_moves_per_game;
  @FXML private Label     total_win_rate;

  @FXML private Label     chess_games_played;
  @FXML private Label     chess_wins;
  @FXML private Label     chess_draws;
  @FXML private Label     chess_losses;
  @FXML private Label     chess_best_win_streak;
  @FXML private Label     chess_avg_moves_per_game;
  @FXML private Label     chess_win_rate;

  @FXML private Label     connectfour_games_played;
  @FXML private Label     connectfour_wins;
  @FXML private Label     connectfour_draws;
  @FXML private Label     connectfour_losses;
  @FXML private Label     connectfour_best_win_streak;
  @FXML private Label     connectfour_avg_moves_per_game;
  @FXML private Label     connectfour_win_rate;

  @FXML private Label     ttt_games_played;
  @FXML private Label     ttt_wins;
  @FXML private Label     ttt_draws;
  @FXML private Label     ttt_losses;
  @FXML private Label     ttt_best_win_streak;
  @FXML private Label     ttt_avg_moves_per_game;
  @FXML private Label     ttt_win_rate;

  // Avg moves per game and win rate are not yet tracked in the GameStats, no total stats too



  @FXML
  public void initialize() {
    showProfileInfo();
    showChessStats();
    showConnectFourStats();
    showTicTacToeStats();
  }

  @FXML
  private void showProfileInfo() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    usernameDisplay.setText(user.getUsername());
    profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(user.getProfileIcon()))));
    playerLevel.setText("Level " + user.calculateLevel());
    playerXP.setText(user.getTotalExp() + " XP");
    // Should images of xp bar be added?
  }

  @FXML
  private void showChessStats(){
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    chess_games_played.setText(String.valueOf(Objects.requireNonNull(user).getGameStats().getChessGamesPlayed()));
    chess_wins.setText(String.valueOf(user.getGameStats().getChessWins()));
    chess_draws.setText(String.valueOf(user.getGameStats().getChessDraws()));
    chess_losses.setText(String.valueOf(user.getGameStats().getChessLosses()));
    chess_best_win_streak.setText(String.valueOf(user.getGameStats().getChessBestWinStreak()));
  }

  @FXML
  private void showConnectFourStats(){
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    connectfour_games_played.setText(String.valueOf(Objects.requireNonNull(user).getGameStats().getConnect4GamesPlayed()));
    connectfour_wins.setText(String.valueOf(user.getGameStats().getConnect4Wins()));
    connectfour_draws.setText(String.valueOf(user.getGameStats().getConnect4Draws()));
    connectfour_losses.setText(String.valueOf(user.getGameStats().getConnect4Losses()));
    connectfour_best_win_streak.setText(String.valueOf(user.getGameStats().getConnect4BestWinStreak()));
  }

  @FXML
  private void showTicTacToeStats(){
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    ttt_games_played.setText(String.valueOf(Objects.requireNonNull(user).getGameStats().getTicTacToeGamesPlayed()));
    ttt_wins.setText(String.valueOf(user.getGameStats().getTicTacToeWins()));
    ttt_draws.setText(String.valueOf(user.getGameStats().getTicTacToeDraws()));
    ttt_losses.setText(String.valueOf(user.getGameStats().getTicTacToeLosses()));
    ttt_best_win_streak.setText(String.valueOf(user.getGameStats().getTicTacToeBestWinStreak()));
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
