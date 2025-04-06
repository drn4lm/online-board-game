package com.omg.gui;


import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class ProfileController
{
  @FXML
  private VBox currentPage;
  @FXML
  private BorderPane mainPane;
  public void setBorderPane(BorderPane pane) {
    this.mainPane = pane;
  }
}
