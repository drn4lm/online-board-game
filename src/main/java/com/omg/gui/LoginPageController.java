package com.omg.gui;

import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginPageController
{
  @FXML
  private TextField usernameField;

  @FXML
  private PasswordField passwordField;

  @FXML
  private CheckBox rememberMeCheckBox;

  @FXML
  private Hyperlink forgotPasswordLink;

  @FXML
  private Hyperlink signUpLink;

  @FXML
  private Button loginButton;

  @FXML
  private Label statusLabel; // Label for displaying error or status messages

  private final UserDatabase userDatabase = UserDatabase.getInstance();

  @FXML
  public void initialize()
  {
    loginButton.setOnAction(_ -> handleLogin());
    signUpLink.setOnAction(_ -> handleSignUp());
    forgotPasswordLink.setOnAction(_ -> handleForgotPassword());
  }

  private void handleLogin()
  {
    String username = usernameField.getText().trim();
    String password = passwordField.getText().trim();

    if (username.isEmpty() || password.isEmpty())
    {
      updateStatusLabel("Username and password cannot be empty.", "red");
      return;
    }

    Result<User> result = userDatabase.findByUsername(username);
    if (result.failed())
    {
      updateStatusLabel(result.getErrorMessage(), "red");
      return;
    }

    User user = result.getValue().orElse(null);
    if (user != null && user.getPasswordHash().equals(password))
    {
      updateStatusLabel("Welcome, " + user.getUsername() + "!", "green");
      // Additional logic for successful login
    } else
    {
      updateStatusLabel("Invalid username or password.", "red");
    }
  }

  private void handleSignUp()
  {
    updateStatusLabel("Redirecting to Sign-Up page...", "blue");
    // Logic for sign-up navigation.
  }

  private void handleForgotPassword()
  {
    updateStatusLabel("Redirecting to Password Recovery...", "blue");
    // Logic for password recovery.
  }

  private void updateStatusLabel(String message, String color)
  {
    statusLabel.setText(message);
    statusLabel.setStyle("-fx-text-fill: " + color + ";");
  }
}
