package com.omg.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MatchLeaderboard extends Application {
  private MatchLeaderboardController controller;

  @Override
  public void start(Stage stage) {
    try {
      // Load the FXML file
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/omg/gui/matchleaderboard.fxml"));
      Parent root = loader.load();

      // Get the controller
      controller = loader.getController();

      // Create scene
      Scene scene = new Scene(root);

      // Add the stylesheet
      scene.getStylesheets().add(getClass().getResource("/com/omg/gui/style.css").toExternalForm());

      // Set stage
      stage.setTitle("Match Leaderboard");
      stage.setScene(scene);
      stage.show();

      // Add some test data
      controller.addTestPlayer();
      controller.updateLeaderboard("Player 2", 150, "30 40 40 40", 750, 2);
      controller.updateLeaderboard("Player 3", 90, "20 20 25 25", 400, 3);

    } catch (Exception e) {
      System.out.println("Error loading Match Leaderboard: ");
      e.printStackTrace();
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}