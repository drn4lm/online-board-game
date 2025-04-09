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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.input.MouseEvent;



import com.omg.log.Log;

public class HomepageController
{
  @FXML
  private HBox profileBox;

  @FXML
  private VBox mainContentArea;

  @FXML
  private Button chessGamepageButton;

  @FXML
  private Button connectFourGamepageButton;

  @FXML
  private VBox gameCardChess;

  @FXML
  private VBox gameCardConnectFour;

  @FXML
  private VBox gameCardTictactoe;

  @FXML
  private Button tictactoeGamepageButton;

  @FXML
  private BorderPane mainPane;

  @FXML
  private VBox currentPage;

  @FXML
  private Label usernameDisplay;

  @FXML
  private ImageView profileIcon;

  @FXML
  public void initialize() {
    updateUI();
  }

  @FXML
  private void updateUI() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User user = userService.getUser().orElse(null);
    usernameDisplay.setText(user.getUsername());
    profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(user.getProfileIcon()))));
  }

  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    MenuItem    profileOption   = new MenuItem("Profile");
    MenuItem    logoutOption    = new MenuItem("Log Out");

    profileOption.setOnAction(event -> {
      try {
        // Load the new VBox from the FXML file.
        FXMLLoader loader  = new FXMLLoader(getClass().getResource("Profile.fxml"));
        VBox newPage = loader.load();

        ProfileController profileController = loader.getController();
        profileController.setBorderPane(mainPane);

        mainPane.setCenter(newPage);

        currentPage = newPage;

      } catch (IOException e) {
        e.printStackTrace();
      }
    });
    logoutOption.setOnAction(this::openLogoutMenu);
    profileDropdown.getItems().addAll(profileOption, logoutOption);
    profileBox.setOnMouseClicked(event -> profileDropdown.show(profileBox, event.getScreenX(), event.getScreenY()));
    Log.info("Profile dropdown clicked");
  }

  @FXML
  private void openLogoutMenu(ActionEvent event)
  {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Log Out");
    alert.setHeaderText("Are you sure you want to log out?");
    alert.setContentText(null);

    ButtonType logoutButton = new ButtonType("Log Out");
    ButtonType cancelButton = new ButtonType("Cancel");
    alert.getButtonTypes().setAll(logoutButton, cancelButton);
    alert.showAndWait();

    Optional<ButtonType> result = alert.showAndWait();
    if (result.isPresent() && result.get() == logoutButton){
      actionLogOut();
    }
  }

  private void actionLogOut(){
    // TODO: leads to login page
  }
  @FXML
  void switchToChessGamepage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("ChessGamepage.fxml"));
      VBox newPage = loader.load();

      ChessGamepageController chessGamepageController = loader.getController();
      chessGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToTictactoeGamepage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("TictactoeGamepage.fxml"));
      VBox newPage = loader.load();

      TictactoeGamepageController tictactoeGamepageController = loader.getController();
      tictactoeGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }
  @FXML
  void switchToConnectFourGamepage(MouseEvent event) {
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

  @FXML
  void switchToHomePage(MouseEvent event) {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("Mainpage.fxml"));
      VBox newPage = loader.load();

      MainpageController mainpageController = loader.getController();
      mainpageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  private void openSearchProfilesPopUp(ActionEvent event) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("SearchProfiles.fxml"));
      AnchorPane popUp  = loader.load();

      Scene scene = new Scene(popUp);
      scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

      Stage stage = new Stage();
      stage.setTitle("Find Friends");
      stage.setScene(scene);
      stage.initOwner(mainPane.getScene().getWindow());
      stage.initModality(Modality.WINDOW_MODAL);
      stage.show();

    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to search profiles at the moment");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }


  @FXML
  void switchToSettingsPage(MouseEvent event) {

  }
}

