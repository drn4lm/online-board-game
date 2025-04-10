package com.omg.gui;

import com.omg.profile.AccountService;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.utils.CredentialStorage;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Login Page.
 *
 * @version 1.0.0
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

  @FXML
  private HomepageController homepageController;

  /**
   * Initializes the login page and sets up event handlers.
   */
  @FXML
  public void initialize()
  {
    loginButton.setOnAction(_ -> handleLogin());
    signUpLink.setOnAction(_ -> redirectToSignUp());
    forgotPasswordLink.setOnAction(_ -> redirectToForgotPassword());
    
    // Try to load saved credentials
    String[] savedCredentials = CredentialStorage.getSavedCredentials();
    if (savedCredentials != null) {
      usernameField.setText(savedCredentials[0]);
      passwordField.setText(savedCredentials[1]);
      rememberMeCheckBox.setSelected(true);
      // Optionally auto-login:
      // handleLogin();
    }
  }

  /**
   * Handles user login by validating input and verifying credentials.
   */
  private void handleLogin()
  {
    String sUsername = usernameField.getText().trim();
    String sPassword = passwordField.getText().trim();

    if (sUsername.isEmpty() || sPassword.isEmpty())
    {
      updateStatusLabel("Username and password cannot be empty.", "red");
      return;
    }

    Result<Void> result = AccountService.login(sUsername, sPassword);
    if (result.failed())
    {
      updateStatusLabel(result.getErrorMessage(), "red");
      // Clear saved credentials if login fails
      if (rememberMeCheckBox.isSelected()) {
        CredentialStorage.clearCredentials();
      }
      return;
    }

    User user = ServiceProvider.getInstance().getService(UserService.class).getUser().orElse(null);

    if (user != null)
    {
      // Save or clear credentials based on Remember Me checkbox
      if (rememberMeCheckBox.isSelected()) {
        CredentialStorage.saveCredentials(sUsername, sPassword);
      } else {
        CredentialStorage.clearCredentials();
      }
      
      updateStatusLabel("Welcome, " + user.getUsername() + "!", "green");
      redirectToHomepage();
    } else
    {
      updateStatusLabel("Invalid username or password.", "red");
    }
  }

  /**
   * Redirects the user to the Home Page.
   */
  private void redirectToHomepage()
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(HomepageController.class.getResource("Homepage.fxml"));
      Parent     root   = loader.load();

      // This is to prevent the main interface from having its sidebars get "pushed" out of view.
      stage.setMinWidth(1528);
      stage.setMinHeight(960);

      HomepageController homepageController = loader.getController();

      Stage      stage  = (Stage) rememberMeCheckBox.getScene().getWindow();
      // TODO(TE): Write Remember Me Token.

      stage.getScene().setRoot(root);
      if (!stage.isMaximized())
      {
        stage.sizeToScene();
      }
    } catch (IOException e)
    {
      updateStatusLabel("Error loading Home page.", "red");
      e.printStackTrace();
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
   * @param sMessage The message to display.
   * @param sColor   The color of the text (e.g., red, green, blue).
   */
  private void updateStatusLabel(String sMessage, String sColor)
  {
    statusLabel.setText(sMessage);
    statusLabel.setStyle("-fx-text-fill:" + sColor + ";");
  }

  public String getUsername(){
    return usernameField.getText().trim();
  }
}
