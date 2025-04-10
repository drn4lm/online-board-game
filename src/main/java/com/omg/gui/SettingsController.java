package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.collections.FXCollections;
import java.util.Arrays;
import java.util.Optional;

public class SettingsController {
  @FXML private TextField usernameField;
  @FXML private TextField emailField;
  @FXML private ComboBox<Region> regionComboBox;
  @FXML private CheckBox emailNotificationsCheck;
  @FXML private CheckBox gameInvitesCheck;
  @FXML private CheckBox friendRequestsCheck;
  @FXML private CheckBox profileVisibilityCheck;
  @FXML private CheckBox showOnlineStatusCheck;
  @FXML private CheckBox showGameHistoryCheck;

  private BorderPane mainPane;
  private User currentUser;
  private UserDatabase userDatabase;
  private String currentUsername;

  @FXML
  public void initialize() {
    userDatabase = UserDatabase.getInstance();
    regionComboBox.setItems(FXCollections.observableArrayList(Arrays.asList(Region.values())));
    load_user_settings();
  }

  public void setBorderPane(BorderPane mainPane) {
    this.mainPane = mainPane;
  }

  public void setCurrentUsername(String username) {
    this.currentUsername = username;
    load_user_settings();
  }

  private void load_user_settings() {
    if (currentUsername != null) {
      Result<User> userResult = userDatabase.findByUsername(currentUsername);
      if (userResult.succeeded()) {
        Optional<User> userOptional = userResult.getValue();
        if (userOptional.isPresent()) {
          currentUser = userOptional.get();
          usernameField.setText(currentUser.getUsername());
          emailField.setText(currentUser.getEmail());
          regionComboBox.setValue(currentUser.getRegion());

          emailNotificationsCheck.setSelected(true);
          gameInvitesCheck.setSelected(true);
          friendRequestsCheck.setSelected(true);

          profileVisibilityCheck.setSelected(true);
          showOnlineStatusCheck.setSelected(true);
          showGameHistoryCheck.setSelected(true);
        }
      }
    }
  }

  @FXML
  private void save_settings() {
    if (currentUser != null) {
      String newUsername = usernameField.getText();

      if (!newUsername.equals(currentUsername)) {
        Result<Void> updateResult = userDatabase.updateUsername(currentUsername, newUsername);
        if (!updateResult.succeeded()) {
          show_error("Failed to update username", updateResult.getErrorMessage());
          return;
        }
        currentUsername = newUsername;
      }

      currentUser.setEmail(emailField.getText());
      currentUser.setRegion(regionComboBox.getValue());

      Result<Void> saveResult = userDatabase.saveUser(currentUser);
      if (saveResult.succeeded()) {
        show_success("Settings Saved", "Your settings have been updated successfully.");
      } else {
        show_error("Failed to save settings", saveResult.getErrorMessage());
      }
    }
  }

  @FXML
  private void cancel_changes() {
    load_user_settings();
  }

  private void show_success(String header, String content) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Success");
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
  }

  private void show_error(String header, String content) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
  }
}
