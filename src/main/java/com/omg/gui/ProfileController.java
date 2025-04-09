package com.omg.gui;


import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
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
  @FXML private Label     total_games_played;
  @FXML private Label     chess_games_played;
  @FXML private Label     connectfour_games_played;
  @FXML private Label     ttt_games_played;
  @FXML private Label     total_wins;
  @FXML private Label     chess_wins;
  @FXML private Label     connectfour_wins;
  @FXML private Label     ttt_wins;
  @FXML private Label     total_draws;
  @FXML private Label     chess_draws;
  @FXML private Label     connectfour_draws;
  @FXML private Label     ttt_draws;
  @FXML private Label     total_losses;
  @FXML private Label     chess_losses;
  @FXML private Label     connectfour_losses;
  @FXML private Label     ttt_losses;
  @FXML private Label     total_avg_moves_per_game;
  @FXML private Label     chess_avg_moves_per_game;
  @FXML private Label     connectfour_avg_moves_per_game;
  @FXML private Label     ttt_avg_moves_per_game;
  @FXML private Label     total_win_rate;
  @FXML private Label     chess_win_rate;
  @FXML private Label     connectfour_win_rate;
  @FXML private Label     ttt_win_rate;
  @FXML private Label     total_best_win_streak;
  @FXML private Label     chess_best_win_streak;
  @FXML private Label     connectfour_best_win_streak;
  @FXML private Label     ttt_best_win_streak;



  @FXML
  public void initialize() {
    showProfileInfo();
  }

  @FXML
  private void showProfileInfo() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    usernameDisplay.setText(user.getUsername());
    profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(user.getProfileIcon()))));
    // Level
    // XP
  }

  @FXML
  private void showChessStats(){

  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
