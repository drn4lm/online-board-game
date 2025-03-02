//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.omg.gui;

import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;

public class HelloWorldController {
  private Map<String, String> users = new HashMap();
  @FXML
  private TextField usernameField;
  @FXML
  private PasswordField passwordField;

  public HelloWorldController() {
  }

  @FXML
  protected void handleRegister() {
    String username = this.usernameField.getText();
    String password = this.passwordField.getText();
    if (!username.isEmpty() && !password.isEmpty()) {
      if (this.users.containsKey(username)) {
        this.showAlert("Error", "Username already exists!");
      } else {
        this.users.put(username, password);
        this.showAlert("Success", "Registration successful!");
        this.clearFields();
      }
    } else {
      this.showAlert("Error", "Username and password cannot be empty!");
    }

  }

  @FXML
  protected void handleLogin() {
    String username = this.usernameField.getText();
    String password = this.passwordField.getText();
    if (this.users.containsKey(username) && ((String)this.users.get(username)).equals(password)) {
      this.showAlert("Success", "Login successful!");
      this.clearFields();
    } else {
      this.showAlert("Error", "Invalid username or password!");
    }

  }

  private void showAlert(String title, String message) {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText((String)null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  private void clearFields() {
    this.usernameField.clear();
    this.passwordField.clear();
  }
}
