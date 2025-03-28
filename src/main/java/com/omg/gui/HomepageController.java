package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Objects;

public class HomepageController {
  @FXML
  private HBox profileBox;



  @FXML
  public void showProfileDropdown() {
    ContextMenu profileDropdown = new ContextMenu();
    MenuItem    profileOption    = new MenuItem("Profile");
    MenuItem    logoutOption = new MenuItem("Log Out");
    profileDropdown.getItems().addAll(profileOption, logoutOption);
    profileBox.setOnMouseClicked(event -> profileDropdown.show(profileBox, event.getScreenX(), event.getScreenY()));
  }


}
