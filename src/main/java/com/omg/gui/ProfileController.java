package com.omg.gui;


import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

public class ProfileController
{
  @FXML private VBox currentPage;
  @FXML private BorderPane mainPane;

  @FXML
  public void initialize() {
  }

  public void setUser(String username){
    Result<User> user = ProfileService.findByUsername(username);
  }


  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
