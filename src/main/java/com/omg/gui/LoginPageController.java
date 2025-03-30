package com.omg.gui;

import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Login Page.
 */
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
  private Label statusLabel;

  private final UserDatabase userDatabase = UserDatabase.getInstance();

  /**
   * Initializes the login page and sets up event handlers.
   */
  @FXML
  public void initialize()
  {
    loginButton.setOnAction(_ -> handleLogin());
    signUpLink.setOnAction(_ -> redirectToSignUp());
    forgotPasswordLink.setOnAction(_ -> redirectToForgotPassword());
  }

  /**
   * Handles user login by validating input and verifying credentials.
   */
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
      // Place logic for a successful login (e.g., switch to a dashboard)
    } else
    {
      updateStatusLabel("Invalid username or password.", "red");
    }
  }

  /**
   * Redirects the user to the Sign Up Page.
   */
  private void redirectToSignUp()
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(SignUpPageController.class.getResource("SignUpPage.fxml"));
      Parent     root   = loader.load();
      Stage      stage  = (Stage) signUpLink.getScene().getWindow();

      stage.getScene().setRoot(root);
      if (!stage.isMaximized())
      {
        stage.sizeToScene();
      }
    } catch (IOException e)
    {
      updateStatusLabel("Error loading Sign Up page.", "red");
      e.printStackTrace();
    }
  }

  /**
   * Redirects the user to the Forgot Password Page.
   */
  private void redirectToForgotPassword()
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(ForgotPasswordPageController.class.getResource("ForgotPasswordPage.fxml"));
      Parent     root   = loader.load();
      Stage      stage  = (Stage) signUpLink.getScene().getWindow();

      stage.getScene().setRoot(root);
      if (!stage.isMaximized())
      {
        stage.sizeToScene();
      }
    } catch (IOException e)
    {
      updateStatusLabel("Error loading Forgot Password page.", "red");
      e.printStackTrace();
    }
  }

  /**
   * Updates the status label with the specified message and text color.
   *
   * @param message The message to display.
   * @param color   The color of the text (e.g., red, green, blue).
   */
  private void updateStatusLabel(String message, String color)
  {
    statusLabel.setText(message);
    statusLabel.setStyle("-fx-text-fill:" + color + ";");
  }
}
