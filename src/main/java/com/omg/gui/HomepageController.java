package com.omg.gui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.Stack;
import java.io.IOException;

public class HomepageController {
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
  void switchToConnectFourGamepage(MouseEvent event) {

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
  void switchToTictactoeGamepage(MouseEvent event) {

  }
  @FXML
  private BorderPane mainDashboard;

  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    // Add icons if time permits
    MenuItem profileOption = new MenuItem("Profile");
    MenuItem logoutOption = new MenuItem("Log Out");

    profileOption.setOnAction(event -> {
      try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Profile.fxml"));
        Parent profileContent = loader.load();

        mainContentArea.getChildren().clear();
        mainContentArea.getChildren().add(profileContent);
        mainContentArea.setMaxHeight(Double.MAX_VALUE);

      } catch (IOException e) {
        throw new RuntimeException();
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
}
