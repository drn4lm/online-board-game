package com.omg.gui;

import com.omg.utils.PasswordUtilities;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import com.omg.profile.User;
import com.omg.profile.AccountService;
import com.omg.usermanagement.ProfileService;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import javafx.collections.FXCollections;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Pair;
import java.util.Arrays;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

public class SettingsController {
  @FXML private TextField usernameField;
  @FXML private TextField emailField;


  @FXML private PasswordField currentPasswordField;
  @FXML private PasswordField newPasswordField;
  @FXML private PasswordField confirmPasswordField;
  @FXML private ComboBox<String> securityQuestion1Combo;
  @FXML private ComboBox<String> securityQuestion2Combo;
  @FXML private ComboBox<String> securityQuestion3Combo;
  @FXML private ComboBox<String> securityQuestion4Combo;
  @FXML private ComboBox<String> securityQuestion5Combo;
  @FXML private TextField securityAnswer1Field;
  @FXML private TextField securityAnswer2Field;
  @FXML private TextField securityAnswer3Field;
  @FXML private TextField securityAnswer4Field;
  @FXML private TextField securityAnswer5Field;
  @FXML private Text resultText;

  private List<TextField> allAnswerFields;

  private List<ComboBox<String> > allQuestionCombos;
  private BorderPane mainPane;
  private User currentUser;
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
    // Initialize security question comboboxes.
    securityQuestion1Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    securityQuestion2Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    securityQuestion3Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    securityQuestion4Combo.setItems(FXCollections.observableArrayList(securityQuestions));
    securityQuestion5Combo.setItems(FXCollections.observableArrayList(securityQuestions));

    allAnswerFields = List.of(securityAnswer1Field, securityAnswer2Field, securityAnswer3Field, securityAnswer4Field, securityAnswer5Field);
    allQuestionCombos = List.of(securityQuestion1Combo, securityQuestion2Combo, securityQuestion3Combo, securityQuestion4Combo, securityQuestion5Combo);

    // Get the currently logged in user from UserService

    currentUser = getUser();
    currentUsername = currentUser.getUsername();
    loadUserSettings();
  }

  public void setBorderPane(BorderPane mainPane) {
    this.mainPane = mainPane;
  }

  private void loadUserSettings() {
    if (currentUser != null) {
      usernameField.setText(currentUser.getUsername());
      emailField.setText(currentUser.getEmail());

      // Load security questions and answers
      List<Pair<String, String>> securityQA = currentUser.getSecurityQA();
      if (securityQA != null) {

        int i = 0;

        for (ComboBox<String> question : allQuestionCombos)
        {
            if (securityQA.size() > i) {
              question.setValue(securityQA.get(i).getKey());
            }
            i++;
        }

        i = 0;

        for (TextField answer : allAnswerFields)
        {
          if(securityQA.size() > i) {
            answer.setText(securityQA.get(i).getValue());
          }
          i++;
        }
      }
    }
  }

  @FXML
  private void changePassword() {
    String currentPassword = currentPasswordField.getText();
    String newPassword = newPasswordField.getText();
    String confirmPassword = confirmPasswordField.getText();

    if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
      setResultText("Password change failed. Please make all fields are filled.", Color.RED);
      return;
    }

    if (!newPassword.equals(confirmPassword)) {
      setResultText("Password change failed. Please make sure the new password matches.", Color.RED);
      return;
    }

    // The input password put into the textField must be hashed to properly check if it matches the current password.
    String inputPasswordHash = PasswordUtilities.hashPassword(currentPassword, currentUser.getPasswordSalt()).getValue().get();

    Result<Void> result = AccountService.resetPassword(currentUsername, inputPasswordHash, newPassword);
    if (result.succeeded()) {
      currentPasswordField.clear();
      newPasswordField.clear();
      confirmPasswordField.clear();
      setResultText("Password change succeeded.", Color.LIGHTGREEN);
    } else {
      setResultText("Password change failed. Please make sure the current password is correct.", Color.RED);
    }
  }

  @FXML
  private void updateSecurityQuestions() {

    String[] questions = {
      securityQuestion1Combo.getValue(),
      securityQuestion2Combo.getValue(),
      securityQuestion3Combo.getValue(),
      securityQuestion4Combo.getValue(),
      securityQuestion5Combo.getValue()
    };

    String[] answers = {
      securityAnswer1Field.getText(),
      securityAnswer2Field.getText(),
      securityAnswer3Field.getText(),
      securityAnswer4Field.getText(),
      securityAnswer5Field.getText()
    };

    List<String> securityQuestionsList = new ArrayList<>();
    List<String> securityAnswersList = new ArrayList<>();
    List<Pair<String, String>> securityQA = new ArrayList<>();

    for (int i = 0; i < questions.length; i++) {
      if (questions[i] != null && answers[i] != null && !answers[i].isEmpty() && !questions[i].isEmpty()) {
        securityQuestionsList.add(questions[i]);
        securityAnswersList.add(answers[i]);
        securityQA.add(new Pair<>(securityQuestionsList.get(i), securityAnswersList.get(i)));
      }
    }

    for (int i = 0; i < securityQuestionsList.size(); i++) {
      for (int j = i + 1; j < securityQuestionsList.size(); j++) {
        if (securityQuestionsList.get(i) != null && securityQuestionsList.get(i).equals(securityQuestionsList.get(j))) {
          setResultText("Security question change failed. Do not repeat questions.", Color.RED);
          return;
        }
      }
    }

    if(securityQA.size() > 2) {
      // Update the user's security questions
      currentUser.setSecurityQA(securityQA);

      Result<Void> result = ProfileService.updateSecurityQuestions(currentUsername, securityQA);
      if (result.failed())
      {
        loggedInUser.get().setSecurityQA(securityQA);
        setResultText("Security question change failed: " + result.getErrorMessage(), Color.RED);
      }
      else{
        setResultText("Security question change succeeded.", Color.LIGHTGREEN);
      }
    } else {
      setResultText("Security question change failed. You must have at least 3 questions.", Color.RED);
    }
  }

  private void setResultText(String text, Color color) {
    resultText.setText(text);
    resultText.setFill(color);
  }

  private User getUser() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    return userService.getUser().orElse(null);
  }
}