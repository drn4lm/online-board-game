package com.omg.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class HelloWorldController
{
  private Stage stage;
  private Scene scene;
  private Parent root;

  @FXML
  private void handleButtonClick()
  {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle("Hello World");
    alert.setHeaderText(null);
    alert.setContentText("Hello, World!");
    alert.showAndWait();
  }

  public void switchToScene1(ActionEvent event) throws IOException {

    root = FXMLLoader.load(getClass().getResource("Homepage.fxml"));

    stage = (Stage)((Node)event.getSource()).getScene().getWindow();

    scene = new Scene(root);

    stage.setScene(scene);

    stage.show();

  }
}
