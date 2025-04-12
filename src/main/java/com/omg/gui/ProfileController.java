package com.omg.gui;


import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class ProfileController
{
  private HomepageController homepageController;

  @FXML private VBox       currentPage;
  @FXML private BorderPane mainPane;

  @FXML private ImageView profileIcon;
  @FXML private Label     usernameDisplay;
  @FXML private Label     playerLevel;

  @FXML private Label     chess_games_played;
  @FXML private Label     chess_wins;
  @FXML private Label     chess_draws;
  @FXML private Label     chess_losses;
  @FXML private Label     chess_best_win_streak;

  @FXML private Label     connectfour_games_played;
  @FXML private Label     connectfour_wins;
  @FXML private Label     connectfour_draws;
  @FXML private Label     connectfour_losses;
  @FXML private Label     connectfour_best_win_streak;

  @FXML private Label     ttt_games_played;
  @FXML private Label     ttt_wins;
  @FXML private Label     ttt_draws;
  @FXML private Label     ttt_losses;
  @FXML private Label     ttt_best_win_streak;

  @FXML
  public void initialize() {
    showProfileInfo();
    showChessStats();
    showConnectFourStats();
    showTicTacToeStats();
  }

  @FXML
  public void setHomepageController(HomepageController homepageController){
    this.homepageController = homepageController;
  }

  @FXML
  public void showProfileInfo() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    usernameDisplay.setText(user.getUsername());
    String iconPath = user.getProfileIcon();
    if (iconPath.startsWith("file:")) {
      profileIcon.setImage(new Image(iconPath));
    } else {
      profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath))));
    }
    playerLevel.setText("Level " + user.calculateLevel());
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

  @FXML
  private void editProfile(ActionEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("EditProfile.fxml"));
      AnchorPane popUp  = loader.load();

      Scene scene = new Scene(popUp);
      scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

      EditProfileController controller = loader.getController();
      controller.setProfileController(this);
      controller.setHomepageController(homepageController);

      Stage stage = new Stage();
      stage.setTitle("Edit Profile");
      stage.setScene(scene);
      stage.initOwner(mainPane.getScene().getWindow());
      stage.initModality(Modality.WINDOW_MODAL);
      stage.show();

    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to edit profile at the moment");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
