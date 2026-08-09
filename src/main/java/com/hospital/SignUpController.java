package com.hospital;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class SignUpController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField patientIdField; 

    @FXML
    private Label errorLabel;

    FileHandler fileHandler = new FileHandler();

    @FXML
    public void handleSignUp(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String patientId = patientIdField.getText().trim(); 

        
        if (username.isEmpty() || password.isEmpty() || phone.isEmpty()
                || email.isEmpty() || patientId.isEmpty()) {
            errorLabel.setText("Please fill all fields!");
            return;
        }

        if (phone.length() != 11) {
            errorLabel.setText("Phone must be 11 digits!");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            errorLabel.setText("Please enter a valid email!");
            return;
        }

        
        boolean patientExists = false;
        for (Patient p : fileHandler.loadPatients()) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                patientExists = true;
                break;
            }
        }
        if (!patientExists) {
            errorLabel.setText("Patient ID not found! Please check with reception.");
            return;
        }

        if (fileHandler.isUsernameTaken(username)) {
            errorLabel.setText("Username already taken! Choose another.");
            return;
        }

        Relative relative = new Relative(username, password, phone, email, patientId); 
        fileHandler.saveRelative(relative);

        errorLabel.setText("");
        goToLoginWithMessage(event);
    }

    private void goToLoginWithMessage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/login.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            errorLabel.setText("Error loading login screen!");
        }
    }

    @FXML
    public void goToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/login.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            errorLabel.setText("Error loading login screen!");
        }
    }
}
