package com.omg.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Forgot Password Page.
 */
public class ForgotPasswordPageController
{
  @FXML
  private TextField emailField;

  @FXML
  private Button resetPasswordButton;

  @FXML
  private Label statusLabel;

  @FXML
  private Hyperlink loginLink;

  /**
   * Initializes the forgot password page and attaches event handlers.
   */
  @FXML
  public void initialize()
  {
    resetPasswordButton.setOnAction(_ -> handleResetPassword());
    loginLink.setOnAction(_ -> redirectToLogin());
  }

  /**
   * Handles the password reset action.
   */
  private void handleResetPassword()
  {
    String email = emailField.getText().trim();
    if (email.isEmpty())
    {
      updateStatus("Email is required.", "red");
      return;
    }
    // In a real application, integrate with your email service.
    updateStatus("Password reset instructions sent to " + email, "green");
  }

  /**
   * Redirects the user back to the Login Page.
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
   * Updates the status label with a given message and text color.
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
