package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.Stack;

public class HomepageController {
  @FXML
  private HBox profileBox;

  @FXML
  private AnchorPane profileAnchorPane;



  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    MenuItem    profileOption    = new MenuItem("Profile");
    MenuItem    logoutOption = new MenuItem("Log Out");

    profileOption.setOnAction(this::openProfileScreen);
    logoutOption.setOnAction(this::openLogoutMenu);
    profileDropdown.getItems().addAll(profileOption, logoutOption);
    profileBox.setOnMouseClicked(event -> profileDropdown.show(profileBox, event.getScreenX(), event.getScreenY()));
  }

  @FXML
  private void openProfileScreen(ActionEvent event) {
//    FXMLLoader root = new FXMLLoader(getClass().getResource("Profile.fxml"));
    Stage      profileStage = new Stage();
    profileStage.setTitle("Profile");
    VBox profileContent = new VBox();

    Scene profileScene = new Scene(profileContent, 400, 300);
    profileStage.setScene(profileScene);
    profileStage.show();
  }

  @FXML
  private void openLogoutMenu(ActionEvent event) {
    Stage      profileStage = new Stage();
    profileStage.setTitle("Profile");
    VBox profileContent = new VBox();

    Scene profileScene = new Scene(profileContent, 400, 300);
    profileStage.setScene(profileScene);
    profileStage.show();
  }

}
