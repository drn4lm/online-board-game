package com.omg.gui;

import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller for the Sign Up Page.
 * <p>
 * This controller allows the user to create an account by providing a username,
 * email, and password (with confirmation). The user must also select and answer
 * at least three security questions. Questions already selected in one ComboBox
 * are removed from the available options of the other ComboBoxes.
 * </p>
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

  // Security question and answer fields for up to 5 pairs.
  @FXML
  private ComboBox<String> securityQuestion1;
  @FXML
  private TextField        securityAnswer1;
  @FXML
  private ComboBox<String> securityQuestion2;
  @FXML
  private TextField        securityAnswer2;
  @FXML
  private ComboBox<String> securityQuestion3;
  @FXML
  private TextField        securityAnswer3;
  @FXML
  private ComboBox<String> securityQuestion4;
  @FXML
  private TextField        securityAnswer4;
  @FXML
  private ComboBox<String> securityQuestion5;
  @FXML
  private TextField        securityAnswer5;

  private final UserDatabase m_UserDatabase = UserDatabase.getInstance();

  // Predefined standard security questions.
  private final List<String> m_StandardQuestions = Arrays.asList("What is your mother's maiden name?", "What was the name of your first pet?", "What country did you live in as a child?", "In what city were you born?", "What is your favorite book?", "What is your favorite food?");

  // A list holding all the security question ComboBoxes.
  private List<ComboBox<String>> m_QuestionComboBoxes;

  @SuppressWarnings("unused")
  @FXML
  public void initialize()
  {
    // Initialize the list of ComboBoxes.
    m_QuestionComboBoxes = Arrays.asList(securityQuestion1, securityQuestion2, securityQuestion3, securityQuestion4, securityQuestion5);

    // Populate each ComboBox with the full list of standard questions
    // and set up a listener to update items on selection changes.
    for (ComboBox<String> cb : m_QuestionComboBoxes)
    {
      cb.setItems(FXCollections.observableArrayList(m_StandardQuestions));
      cb.valueProperty().addListener((obs, oldVal, newVal) -> updateComboBoxes());
    }

    signUpButton.setOnAction(_ -> handleSignUp());
    loginLink.setOnAction(_ -> redirectToLogin());
  }

  /**
   * Updates the available questions in each ComboBox by excluding questions that
   * have already been selected in the other ComboBoxes.
   */
  private void updateComboBoxes()
  {
    // Build a set of selected questions.
    Set<String> selected = new HashSet<>();
    for (ComboBox<String> cb : m_QuestionComboBoxes)
    {
      String sValue = cb.getValue();
      if (sValue != null)
      {
        selected.add(sValue);
      }
    }

    // For each ComboBox, update available items by allowing the current selection
    // plus any question that is not already selected in any other ComboBox.
    for (ComboBox<String> cb : m_QuestionComboBoxes)
    {
      String       sCurrent  = cb.getValue();
      List<String> available = new ArrayList<>();
      for (String sQuestion : m_StandardQuestions)
      {
        // If this question is already selected in another ComboBox, skip it.
        // However, always include the current value in its own list.
        if (selected.contains(sQuestion) && (sCurrent == null || !sQuestion.equals(sCurrent)))
        {
          continue;
        }
        available.add(sQuestion);
      }
      ObservableList<String> items = cb.getItems();
      items.setAll(available);
    }
  }

  /**
   * Handles the user registration process.
   */
  private void handleSignUp()
  {
    String sUsername        = usernameField.getText().trim();
    String sEmail           = emailField.getText().trim();
    String sPassword        = passwordField.getText().trim();
    String sConfirmPassword = confirmPasswordField.getText().trim();

    if (sUsername.isEmpty() || sEmail.isEmpty() || sPassword.isEmpty() || sConfirmPassword.isEmpty())
    {
      updateStatus("All fields are required.", "red");
      return;
    }

    if (!sPassword.equals(sConfirmPassword))
    {
      updateStatus("Passwords do not match.", "red");
      return;
    }

    // Collect security Q&A pairs.
    List<Pair<String, String>> securityQAList = new ArrayList<>();
    addSecurityQA(securityQuestion1, securityAnswer1, securityQAList);
    addSecurityQA(securityQuestion2, securityAnswer2, securityQAList);
    addSecurityQA(securityQuestion3, securityAnswer3, securityQAList);
    addSecurityQA(securityQuestion4, securityAnswer4, securityQAList);
    addSecurityQA(securityQuestion5, securityAnswer5, securityQAList);

    if (securityQAList.size() < 3)
    {
      updateStatus("Please select and answer at least 3 security questions.", "red");
      return;
    }

    // Create the user object with the provided details and security QAs.
    User newUser = new User(sUsername, sConfirmPassword, sEmail);
    newUser.setSecurityQA(securityQAList);
    Result<Void> result = m_UserDatabase.saveUser(newUser);

    if (result.failed())
    {
      updateStatus(result.getErrorMessage(), "red");
    } else
    {
      updateStatus("Account created successfully!", "green");
      redirectToLogin();
    }
  }

  /**
   * Adds a security question and its answer from the supplied controls to the
   * list.
   *
   * @param questionCombo the ComboBox for selecting the question.
   * @param answerField   the text field for providing the answer.
   * @param list          the list to add the question/answer pair if valid.
   */
  private void addSecurityQA(ComboBox<String> questionCombo, TextField answerField, List<Pair<String, String>> list)
  {
    String sQuestion = questionCombo.getValue();
    String sAnswer   = answerField.getText().trim();
    if (sQuestion != null && !sAnswer.isEmpty())
    {
      list.add(new Pair<>(sQuestion, sAnswer));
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
   * Updates the status label with the given message and text color.
   *
   * @param sMessage the message to display.
   * @param sColor   the text color (e.g., "red", "green").
   */
  private void updateStatus(String sMessage, String sColor)
  {
    statusLabel.setText(sMessage);
    statusLabel.setStyle("-fx-text-fill:" + sColor + ";");
  }
}
