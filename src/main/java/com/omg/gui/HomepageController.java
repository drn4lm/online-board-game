package com.omg.gui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.Stack;
import java.io.IOException;

public class HomepageController
{
  @FXML
  private void handleButtonClick()
  {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle("Hello World");
    alert.setHeaderText(null);
    alert.setContentText("Hello, World!");
    alert.showAndWait();
  }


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
  private HBox profileBox;

  @FXML
  private VBox currentPage;


  @FXML
  private VBox mainContentArea;


  @FXML
  public void initialize() {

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
  void switchToProfilePage(MouseEvent event) {

  }

  @FXML
  void switchToSettingsPage(MouseEvent event) {

  }
  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    // Add icons if time permits
    MenuItem profileOption = new MenuItem("Profile");
    MenuItem logoutOption = new MenuItem("Log Out");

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
    // leads to login page
  }


  @FXML
  private void handleTicTacToeClick() {
    try {

      FXMLLoader loader = new FXMLLoader(getClass().getResource("TicTacToe.fxml"));
      Parent root = loader.load();

      Scene scene = new Scene(root, 600, 450);
      scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

      Stage stage = new Stage();
      stage.setTitle("Tic Tac Toe");
      stage.setScene(scene);
      stage.setResizable(false);
      stage.show();

    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Tic Tac Toe");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  } //check/
}

