package com.omg.gui;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;


import com.omg.log.Log;

public class HomepageController
{
  @FXML
  private HBox profileBox;

  @FXML
  private HBox homeTab;

  @FXML
  private HBox settingsTab;

  @FXML
  private HBox chessTab;

  @FXML
  private HBox connectFourTab;

  @FXML
  private HBox tictactoeTab;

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

  private double initialWidth = 1528;

  private double initialHeight = 960;

  private List<HBox> allTabs;

  @FXML
  public void initialize() {
    Scale scale = new Scale(1, 1);
    mainPane.getTransforms().add(scale);

    allTabs = List.of(homeTab, settingsTab, chessTab, connectFourTab, tictactoeTab);

    Platform.runLater(() -> {
      switchToHomePage();
    });
  }

  private void handleTabClick(HBox clickedTab) {
    for (HBox tab : allTabs) {
      setTabClicked(tab, tab == clickedTab);
    }
  }

  private void setTabClicked(HBox tab, boolean clicked) {
    ObservableList<String> styleClasses = tab.getStyleClass();

    styleClasses.removeAll("clicked-true", "clicked-false");

    if (clicked) {
      styleClasses.add("clicked-true");
    } else {
      styleClasses.add("clicked-false");
    }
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
      chessGamepageController.setInitialWidth(initialWidth);
      chessGamepageController.setInitialHeight(initialHeight);
      chessGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(chessTab);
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
      tictactoeGamepageController.setInitialWidth(initialWidth);
      tictactoeGamepageController.setInitialHeight(initialHeight);
      tictactoeGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(tictactoeTab);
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
      connectFourGamepageController.setInitialWidth(initialWidth);
      connectFourGamepageController.setInitialHeight(initialHeight);
      connectFourGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(connectFourTab);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  // This method is overloaded because it is also called outside the click homepage button.
  @FXML
  void switchToHomePage(MouseEvent event) {
    switchToHomePage();
  }

  private void switchToHomePage() {
    try {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(getClass().getResource("Mainpage.fxml"));
      VBox newPage = loader.load();

      MainpageController mainpageController = loader.getController();

      mainpageController.setInitialWidth(initialWidth);
      mainpageController.setInitialHeight(initialHeight);
      mainpageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(homeTab);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToProfilePage(MouseEvent event) {

  }

  @FXML
  void switchToSettingsPage(ActionEvent event) {
    try {
      // Load the Settings page from FXML
      FXMLLoader loader = new FXMLLoader(getClass().getResource("Settings.fxml"));
      VBox settingsPage = loader.load();

      // Get the controller and set up any necessary references
      SettingsController settingsController = loader.getController();
      settingsController.setBorderPane(mainPane);
      
      // Get the current username from the profile box text
      Text usernameText = (Text) profileBox.getChildren().stream()
          .filter(node -> node instanceof Text)
          .findFirst()
          .orElse(null);
      
      if (usernameText != null) {
        settingsController.setCurrentUsername(usernameText.getText());
      }

      // Set the settings page as the center content
      mainPane.setCenter(settingsPage);
      currentPage = settingsPage;

    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Failed to load Settings");
      alert.setContentText("An error occurred while loading the settings page.");
      alert.showAndWait();
    }
  }
}

