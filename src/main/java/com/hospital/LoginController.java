package com.hospital;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisible;
    @FXML private Label errorLabel;

    private boolean isPasswordVisible = false;
    private int attemptCount = 0;
    private static final int MAX_ATTEMPTS = 3;

    FileHandler fileHandler = new FileHandler();

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = isPasswordVisible ? passwordVisible.getText() : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password!");
            errorLabel.setStyle("-fx-text-fill: #E53935;");
            return;
        }

        if (fileHandler.checkLogin(username, password)) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/Dashboard.fxml"));
                Parent root = loader.load();
                Scene currentScene = ((Node) event.getSource()).getScene();
                currentScene.setRoot(root);
            } catch (Exception e) {
                errorLabel.setText("Error loading dashboard!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
            }

        } else if (fileHandler.checkRelativeLogin(username, password)) {
            try {
                int totalPatients = fileHandler.loadPatients().size();

                Alert welcome = new Alert(Alert.AlertType.INFORMATION);
                welcome.setTitle("Welcome to HAPS");
                welcome.setHeaderText("🏥 Welcome to Hospital Appointment Priority System");
                welcome.setContentText("Currently " + totalPatients + " patients are admitted in this hospital.\n" +
                        "You can view your patient's status below.");
                welcome.showAndWait();

                // NEW: Get the patient ID linked to this relative
                String relativePatientId = fileHandler.getRelativePatientId(username);

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/viewPatients.fxml"));
                Parent root = loader.load();
                ViewPatientsController controller = loader.getController();
                controller.setRelativeMode(true, relativePatientId); // NEW: pass patientId
                Scene currentScene = ((Node) event.getSource()).getScene();
                currentScene.setRoot(root);
            } catch (Exception e) {
                errorLabel.setText("Error loading patient view!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
            }

        } else {
            attemptCount++;
            int remaining = MAX_ATTEMPTS - attemptCount;

            if (attemptCount >= MAX_ATTEMPTS) {
                errorLabel.setText("Too many failed attempts. Please restart!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
                usernameField.setDisable(true);
                passwordField.setDisable(true);
                passwordVisible.setDisable(true);
            } else {
                errorLabel.setText("Invalid credentials! " + remaining + " attempts remaining.");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
            }
        }
    }

    @FXML
    public void goToSignUp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/SignUp.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            errorLabel.setText("Sign Up screen not ready yet!");
            errorLabel.setStyle("-fx-text-fill: #E53935;");
        }
    }

    @FXML
    public void handleForgotPassword(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Security Question: What is the hospital's secret code?");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField answerField = new TextField();
        answerField.setPromptText("Enter Security Answer");
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Enter New Password");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");

        VBox vbox = new VBox(8);
        vbox.getChildren().addAll(
                new Label("Security Answer:"), answerField,
                new Label("New Password:"), newPasswordField,
                new Label("Confirm Password:"), confirmPasswordField
        );
        dialog.getDialogPane().setContent(vbox);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String answer = answerField.getText().trim();
                String newPassword = newPasswordField.getText().trim();
                String confirmPassword = confirmPasswordField.getText().trim();

                if (!fileHandler.checkSecurityAnswer(answer)) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText("Security answer is incorrect!");
                    alert.showAndWait();
                    return;
                }

                if (newPassword.isEmpty() || !newPassword.equals(confirmPassword)) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText("Passwords do not match or are empty!");
                    alert.showAndWait();
                    return;
                }

                fileHandler.resetPassword(newPassword);
                attemptCount = 0;
                usernameField.setDisable(false);
                passwordField.setDisable(false);
                passwordVisible.setDisable(false);
                errorLabel.setText("");

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setContentText("Password reset successful! Please login with your new password.");
                success.showAndWait();
            }
        });
    }

    @FXML
    public void togglePassword() {
        if (isPasswordVisible) {
            passwordField.setText(passwordVisible.getText());
            passwordField.setVisible(true);
            passwordVisible.setVisible(false);
            isPasswordVisible = false;
        } else {
            passwordVisible.setText(passwordField.getText());
            passwordVisible.setVisible(true);
            passwordField.setVisible(false);
            isPasswordVisible = true;
        }
    }
}
