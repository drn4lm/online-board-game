package com.boardgame.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class HelloWorldController {
    @FXML
    private void handleButtonClick() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Hello World");
        alert.setHeaderText(null);
        alert.setContentText("Hello, World!");
        alert.showAndWait();
    }
}
