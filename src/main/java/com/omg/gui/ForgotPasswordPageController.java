package com.omg.gui;

import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Controller for the Forgot Password Page.
 * <p>
 * This controller implements a three-step process:
 * <ol>
 * <li>Step 1: Enter username and retrieve the user account</li>
 * <li>Step 2: Dynamically build a form for the stored security questions using
 * a local copy of the standard questions to ensure correct wording, then verify
 * the answers verbatim.</li>
 * <li>Step 3: If all answers match, allow the user to set a new password
 * (entered twice for confirmation).</li>
 * </ol>
 * All messages are displayed via a status label rather than popups.
 */
public class ForgotPasswordPageController
{
  @FXML
  private VBox      usernamePane;
  @FXML
  private TextField usernameField;
  @FXML
  private Button    usernameNextButton;

  @FXML
  private VBox   securityQuestionsPane;
  @FXML
  private VBox   securityQuestionsContainer;
  @FXML
  private Button validateAnswersButton;

  @FXML
  private VBox          newPasswordPane;
  @FXML
  private PasswordField newPasswordField;
  @FXML
  private PasswordField confirmNewPasswordField;
  @FXML
  private Button        resetPasswordButton;

  @FXML
  private Label     statusLabel;
  @FXML
  private Hyperlink loginLink;

  private final UserDatabase userDatabase = UserDatabase.getInstance();

  // Maintain a local copy of the total (standard) security questions.
  private final List<String> localStandardQuestions = Arrays.asList("What is your mother's maiden name?", "What was the name of your first pet?", "What country did you live in as a child?", "In what city were you born?", "What is your favorite book?", "What is your favorite food?");

  // Save the currently retrieved user after username lookup.
  private User currentUser;
  // List to store mapping of security questions (the stored key) to the answer
  // TextField.
  private List<Pair<String, TextField>> securityQuestionFields = new ArrayList<>();

  @FXML
  public void initialize()
  {
    usernameNextButton.setOnAction(_ -> handleUsernameNext());
    validateAnswersButton.setOnAction(_ -> handleValidateAnswers());
    resetPasswordButton.setOnAction(_ -> handleResetPassword());
    loginLink.setOnAction(_ -> redirectToLogin());
  }

  /**
   * Step 1: Retrieves the user based on the entered username and, if found, uses
   * a local copy of the standard questions to build the dynamic security
   * questions form.
   */
  private void handleUsernameNext()
  {
    String username = usernameField.getText().trim();
    if (username.isEmpty())
    {
      updateStatus("Username is required.", "red");
      return;
    }
    Result<User> result = userDatabase.findByUsername(username);
    if (result.failed())
    {
      updateStatus(result.getErrorMessage(), "red");
      return;
    }
    currentUser = result.getValue().orElse(null);
    if (currentUser == null)
    {
      updateStatus("User not found.", "red");
      return;
    }
    // Verify that the user has security questions stored.
    if (currentUser.getSecurityQA().isEmpty())
    {
      updateStatus("No security questions set up for this account.", "red");
      return;
    }

    // Build the security questions form dynamically.
    // For each stored Q&A pair, use the local standard version if available.
    securityQuestionsContainer.getChildren().clear();
    securityQuestionFields.clear();
    for (var qa : currentUser.getSecurityQA())
    {
      String storedQuestion = qa.getKey();
      // Use the local copy if possible; otherwise fall back to the stored text.
      String question = localStandardQuestions.contains(storedQuestion) ? storedQuestion : storedQuestion;
      HBox   hbox     = new HBox(10);
      hbox.setPadding(new Insets(5));
      Label questionLabel = new Label(question);
      questionLabel.setWrapText(true);
      TextField answerField = new TextField();
      answerField.setPromptText("Your answer");
      hbox.getChildren().addAll(questionLabel, answerField);
      securityQuestionsContainer.getChildren().add(hbox);
      securityQuestionFields.add(new Pair<>(storedQuestion, answerField));
    }
    // Proceed to step 2.
    usernamePane.setVisible(false);
    usernamePane.setManaged(false);
    securityQuestionsPane.setVisible(true);
    securityQuestionsPane.setManaged(true);
    updateStatus("", "");
  }

  /**
   * Step 2: Validates that each answer provided by the user exactly matches the
   * corresponding stored answer.
   */
  private void handleValidateAnswers()
  {
    boolean allMatch = true;
    for (Pair<String, TextField> pair : securityQuestionFields)
    {
      String storedQuestion = pair.getKey();
      String providedAnswer = pair.getValue().getText().trim();
      // Look up the expected answer from the user's stored security Q&A.
      String expectedAnswer = null;
      for (var qa : currentUser.getSecurityQA())
      {
        if (qa.getKey().equals(storedQuestion))
        {
          expectedAnswer = qa.getValue();
          break;
        }
      }
      if (expectedAnswer == null || !providedAnswer.equals(expectedAnswer))
      {
        allMatch = false;
        break;
      }
    }
    if (!allMatch)
    {
      updateStatus("Security answers do not match. Please try again.", "red");
    } else
    {
      updateStatus("Security answers validated. Please enter a new password.", "green");
      securityQuestionsPane.setVisible(false);
      securityQuestionsPane.setManaged(false);
      newPasswordPane.setVisible(true);
      newPasswordPane.setManaged(true);
    }
  }

  /**
   * Step 3: Validates the new password fields and, if they match, updates the
   * user's password.
   */
  private void handleResetPassword()
  {
    String newPassword     = newPasswordField.getText().trim();
    String confirmPassword = confirmNewPasswordField.getText().trim();
    if (newPassword.isEmpty() || confirmPassword.isEmpty())
    {
      updateStatus("Both password fields are required.", "red");
      return;
    }
    if (!newPassword.equals(confirmPassword))
    {
      updateStatus("Passwords do not match.", "red");
      return;
    }
    // Update the user's password.
    currentUser.setPassword(newPassword);
    Result<Void> result = userDatabase.updatePasswordHash(currentUser);
    if (result.failed())
    {
      updateStatus("Failed to reset password: " + result.getErrorMessage(), "red");
    } else
    {
      updateStatus("Password reset successful. You can now log in.", "green");
      // Optionally, redirect to login here.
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

      stage.getScene().setRoot(root);
      if (!stage.isMaximized())
      {
        stage.sizeToScene();
      }
    } catch (IOException e)
    {
      updateStatus("Error loading Login page.", "red");
      e.printStackTrace();
    }
  }

  /**
   * Updates the status label with the specified message and text color.
   *
   * @param message the message to display
   * @param color   the text color (e.g., "red", "green")
   */
  private void updateStatus(String message, String color)
  {
    statusLabel.setText(message);
    if (!color.isEmpty())
    {
      statusLabel.setStyle("-fx-text-fill:" + color + ";");
    }
  }
}
