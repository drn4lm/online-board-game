package com.omg.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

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
  private void showProfileDropdown() {
    // TODO: Implement profile dropdown logic
    System.out.println("Profile dropdown clicked");
  }

  @FXML
  private void handleTicTacToeClick() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("TicTacToe.fxml"));
      Parent root = loader.load();

      Stage stage = new Stage();
      stage.setTitle("Tic Tac Toe");
      stage.setScene(new Scene(root, 300, 400)); // ⬅️ Explicit width & height
      stage.setResizable(false); // Optional: prevent user resizing
      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
      Alert alert = new Alert(AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Tic Tac Toe");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

}