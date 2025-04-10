package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.profile.AccountService;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.collections.FXCollections;
import javafx.util.Pair;
import java.util.Arrays;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

public class SettingsController {
  @FXML private TextField usernameField;
  @FXML private TextField emailField;
  @FXML private ComboBox<Region> regionComboBox;
  
  // Security fields
  @FXML private PasswordField currentPasswordField;
  @FXML private PasswordField newPasswordField;
  @FXML private PasswordField confirmPasswordField;
  @FXML private ComboBox<String> securityQuestion1Combo;
  @FXML private ComboBox<String> securityQuestion2Combo;
  @FXML private TextField securityAnswer1Field;
  @FXML private TextField securityAnswer2Field;

  private BorderPane mainPane;
  private User currentUser;
  private UserDatabase userDatabase;
  private String currentUsername;

  private final List<String> securityQuestions = Arrays.asList(
    "What is your mother's maiden name?",
    "What was the name of your first pet?",
    "What was your childhood nickname?",
    "What is the name of the street you grew up on?",
    "What was the make of your first car?",
    "What was your favorite food as a child?",
    "Where did you meet your spouse/significant other?",
    "What is your favorite book?",
    "What is the name of your favorite childhood teacher?",
    "What is your favorite movie?"
  );

  @FXML
  public void initialize() {
    userDatabase = UserDatabase.getInstance();
    regionComboBox.setItems(FXCollections.observableArrayList(Arrays.asList(Region.values())));
    
    // Initialize security question comboboxes
    securityQuestion1Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    securityQuestion2Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    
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

          // Load security questions and answers
          List<Pair<String, String>> securityQA = currentUser.getSecurityQA();
          if (securityQA.size() >= 2) {
            securityQuestion1Combo.setValue(securityQA.get(0).getKey());
            securityQuestion2Combo.setValue(securityQA.get(1).getKey());
            securityAnswer1Field.setText(securityQA.get(0).getValue());
            securityAnswer2Field.setText(securityQA.get(1).getValue());
          }
        }
      }
    }
  }

  @FXML
  private void change_password() {
    String currentPassword = currentPasswordField.getText();
    String newPassword = newPasswordField.getText();
    String confirmPassword = confirmPasswordField.getText();

    if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
      show_error("Password Change Failed", "All password fields must be filled.");
      return;
    }

    if (!newPassword.equals(confirmPassword)) {
      show_error("Password Change Failed", "New password and confirmation password do not match.");
      return;
    }

    Result<Void> result = AccountService.resetPassword(currentUsername, currentPassword, newPassword);
    if (result.succeeded()) {
      show_success("Password Changed", "Your password has been updated successfully.");
      currentPasswordField.clear();
      newPasswordField.clear();
      confirmPasswordField.clear();
    } else {
      show_error("Password Change Failed", result.getErrorMessage());
    }
  }

  @FXML
  private void update_security_questions() {
    String question1 = securityQuestion1Combo.getValue();
    String question2 = securityQuestion2Combo.getValue();
    String answer1 = securityAnswer1Field.getText();
    String answer2 = securityAnswer2Field.getText();

    if (question1 == null || question2 == null || answer1.isEmpty() || answer2.isEmpty()) {
      show_error("Update Failed", "All security question fields must be filled.");
      return;
    }

    if (question1.equals(question2)) {
      show_error("Update Failed", "Please select different security questions.");
      return;
    }

    List<Pair<String, String>> securityQA = new ArrayList<>();
    securityQA.add(new Pair<>(question1, answer1));
    securityQA.add(new Pair<>(question2, answer2));

    // Update the user's security questions
    currentUser.setSecurityQA(securityQA);
    Result<Void> saveResult = userDatabase.saveUser(currentUser);
    
    if (saveResult.succeeded()) {
      show_success("Security Questions Updated", "Your security questions have been updated successfully.");
    } else {
      show_error("Update Failed", saveResult.getErrorMessage());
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
