package com.hospital;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class AddPatientController {

    @FXML private ComboBox<String> typeBox;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> genderBox;
    @FXML private ComboBox<String> conditionBox;
    @FXML private ComboBox<String> caseTypeBox;
    @FXML private TextField ageField;
    @FXML private ComboBox<String> bloodGroupBox;
    @FXML private TextField phoneField;
    @FXML private ComboBox<String> doctorBox;
    @FXML private Label patientIdLabel;
    @FXML private Label errorLabel;

    FileHandler fileHandler = new FileHandler();

    @FXML
    public void initialize() {
        typeBox.getItems().addAll("Emergency", "Normal");
        genderBox.getItems().addAll("Male", "Female", "Other");
        conditionBox.getItems().addAll("Critical", "Moderate", "Stable");
        bloodGroupBox.getItems().addAll("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-");
        doctorBox.getItems().addAll("Dr. Sara Khan", "Dr. Usman Malik", "Dr. Ayesha Raza", "Dr. Hassan Ali");

        ageField.setDisable(true);
        bloodGroupBox.setDisable(true);
        phoneField.setDisable(true);
        doctorBox.setDisable(true);
        caseTypeBox.setDisable(true);
    }

    @FXML
    public void handleTypeChange() {
        String type = typeBox.getValue();
        if (type == null) return;

        caseTypeBox.getItems().clear();

        if (type.equals("Emergency")) {
            ageField.setDisable(true);
            bloodGroupBox.setDisable(true);
            phoneField.setDisable(true);
            doctorBox.setDisable(true);
            caseTypeBox.setDisable(false);
            caseTypeBox.getItems().addAll("Road Accident", "Heart Attack",
                    "Fire Injury", "Stroke", "Fall Injury");

            nameField.setStyle("-fx-border-color: #E53935; -fx-border-width: 2; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8; " +
                    "-fx-padding: 10; -fx-font-size: 13px;");

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Emergency Alert");
            alert.setHeaderText("⚠️ EMERGENCY PATIENT!");
            alert.setContentText("Immediate attention required!\nOnly essential fields are enabled.");
            alert.showAndWait();

            generateId("Emergency");

        } else {
            ageField.setDisable(false);
            bloodGroupBox.setDisable(false);
            phoneField.setDisable(false);
            doctorBox.setDisable(false);
            caseTypeBox.setDisable(false);
            caseTypeBox.getItems().addAll("Fever", "Flu", "Diabetes",
                    "Routine Checkup", "Blood Test");

            nameField.setStyle("-fx-border-color: #90CAF9; -fx-border-width: 1.5; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8; " +
                    "-fx-padding: 10; -fx-font-size: 13px;");

            generateId("Normal");
        }
    }

    private void generateId(String type) {
        ArrayList<Patient> patients = fileHandler.loadPatients();
        int count = 0;
        for (Patient p : patients) {
            if (p.getType().equals(type)) count++;
        }
        count++;
        if (type.equals("Emergency")) {
            patientIdLabel.setText("E-00" + count);
        } else {
            patientIdLabel.setText("N-00" + count);
        }
    }

    @FXML
    public void handleSubmit(ActionEvent event) {
        String type = typeBox.getValue();
        String name = nameField.getText().trim();
        String gender = genderBox.getValue();
        String condition = conditionBox.getValue();
        String caseType = caseTypeBox.getValue();

        if (type == null || name.isEmpty() || gender == null ||
                condition == null || caseType == null) {
            errorLabel.setText("Please fill all required fields!");
            errorLabel.setStyle("-fx-text-fill: #E53935;");
            return;
        }

        int age = 0;
        String bloodGroup = "";
        String phone = "";
        String doctor = "";

        if (type.equals("Normal")) {
            String ageText = ageField.getText().trim();
            phone = phoneField.getText().trim();

            if (ageText.isEmpty() || bloodGroupBox.getValue() == null ||
                    phone.isEmpty() || doctorBox.getValue() == null) {
                errorLabel.setText("Please fill all required fields!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
                return;
            }

            try {
                age = Integer.parseInt(ageText);
            } catch (NumberFormatException e) {
                errorLabel.setText("Age must be a number!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
                return;
            }

            if (phone.length() != 11) {
                errorLabel.setText("Phone must be 11 digits!");
                errorLabel.setStyle("-fx-text-fill: #E53935;");
                return;
            }

            bloodGroup = bloodGroupBox.getValue();
            doctor = doctorBox.getValue();

        } else {
            doctor = "Dr. Ali Ahmed";
        }

        ArrayList<Patient> patients = fileHandler.loadPatients();
        int tokenCount = 0;
        for (Patient p : patients) {
            if (p.getType().equals(type)) tokenCount++;
        }
        tokenCount++;

        String patientId = type.equals("Emergency") ? "E-00" + tokenCount : "N-00" + tokenCount;
        String token = type.equals("Emergency") ? "E-" + tokenCount : "N-" + tokenCount;
        String arrivalTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        int priority = type.equals("Emergency") ? 1 : 2;

        Patient patient;
        if (type.equals("Emergency")) {
            patient = new EmergencyPatient(patientId, name, age, gender,
                    bloodGroup, phone, type, condition, caseType,
                    arrivalTime, token, doctor, priority, "Waiting");
        } else {
            patient = new NormalPatient(patientId, name, age, gender,
                    bloodGroup, phone, type, condition, caseType,
                    arrivalTime, token, doctor, priority, "Waiting");
        }

        fileHandler.savePatient(patient);

        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Success");
        success.setHeaderText("✅ Patient Added Successfully!");
        success.setContentText("Patient ID: " + patientId +
                "\nToken: " + token +
                "\nCase Type: " + caseType +
                "\nArrival Time: " + arrivalTime +
                "\nDoctor: " + doctor);
        success.showAndWait();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/Dashboard.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}