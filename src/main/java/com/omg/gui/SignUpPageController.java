package com.omg.gui;

import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Sign Up Page.
 */
public class SignUpPageController
{
  @FXML
  private TextField usernameField;

  @FXML
  private TextField emailField;

  @FXML
  private PasswordField passwordField;

  @FXML
  private PasswordField confirmPasswordField;

  @FXML
  private Label statusLabel;

  @FXML
  private Button signUpButton;

  @FXML
  private Hyperlink loginLink;

  private final UserDatabase userDatabase = UserDatabase.getInstance();

  /**
   * Initializes the sign up page and attaches event handlers.
   */
  @FXML
  public void initialize()
  {
    signUpButton.setOnAction(_ -> handleSignUp());
    loginLink.setOnAction(_ -> redirectToLogin());
  }

  /**
   * Handles user registration.
   */
  private void handleSignUp()
  {
    String username        = usernameField.getText().trim();
    String email           = emailField.getText().trim();
    String password        = passwordField.getText().trim();
    String confirmPassword = confirmPasswordField.getText().trim();

    if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty())
    {
      updateStatus("All fields are required.", "red");
      return;
    }

    if (!password.equals(confirmPassword))
    {
      updateStatus("Passwords do not match.", "red");
      return;
    }

    // In production, consider hashing the password.
    User         newUser = new User(username, password, email);
    Result<Void> result  = userDatabase.saveUser(newUser);

    if (result.failed())
    {
      updateStatus(result.getErrorMessage(), "red");
    } else
    {
      updateStatus("Account created successfully!", "green");
      // Optionally auto-redirect to the login page.
      redirectToLogin();
    }
  }

  /**
   * Redirects the user to the Login Page.
   */
  private void redirectToLogin()
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(LoginPageController.class.getResource("LoginPage.fxml"));
      Parent     root   = loader.load();
      Stage      stage  = (Stage) loginLink.getScene().getWindow();
      stage.setScene(new Scene(root));
    } catch (IOException e)
    {
      updateStatus("Error loading Login page.", "red");
      e.printStackTrace();
    }
  }

  /**
   * Updates the status label with the specified message and color.
   *
   * @param message The message to display.
   * @param color   The text color (e.g., red, green, blue).
   */
  private void updateStatus(String message, String color)
  {
    statusLabel.setText(message);
    statusLabel.setStyle("-fx-text-fill:" + color + ";");
  }
}
