package com.omg.gui;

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
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

import com.omg.log.Log;

public class HomepageController
{
  @FXML
  private HBox profileBox;

  @FXML
  private VBox mainContentArea;

  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    MenuItem    profileOption   = new MenuItem("Profile");
    MenuItem    logoutOption    = new MenuItem("Log Out");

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

