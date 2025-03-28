package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Stack;

public class HomepageController {
  @FXML
  private HBox profileBox;

  @FXML
  private VBox mainContentArea;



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
    alert.showAndWait();
  }
}
