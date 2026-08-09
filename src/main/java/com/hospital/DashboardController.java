package com.hospital;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import java.time.LocalDate;
import java.util.ArrayList;

public class DashboardController {

    @FXML
    private Label totalLabel;

    @FXML
    private Label emergencyLabel;

    @FXML
    private Label normalLabel;

    @FXML
    private Label dateLabel;

    FileHandler fileHandler = new FileHandler();

    @FXML
    public void initialize() {

        dateLabel.setText(LocalDate.now().toString());
        dateLabel.setText(LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        loadStats();
    }

    public void loadStats() {
        ArrayList<Patient> patients = fileHandler.loadPatients();
        int total = patients.size();
        int emergency = 0;
        int normal = 0;

        for (Patient p : patients) {
            if (p.getType().equals("Emergency")) {
                emergency++;
            } else {
                normal++;
            }
        }

        totalLabel.setText(String.valueOf(total));
        emergencyLabel.setText(String.valueOf(emergency));
        normalLabel.setText(String.valueOf(normal));
    }

    @FXML
    public void handleAddPatient(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/AddPatient.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            System.out.println("Error loading Add Patient screen: " + e.getMessage());
        }
    }

    @FXML
    public void handleViewPatients(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/viewPatients.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleViewReports() {
        ArrayList<Patient> patients = fileHandler.loadPatients();
        int total = patients.size();
        int emergency = 0, normal = 0;
        int waiting = 0, inTreatment = 0, discharged = 0;

        for (Patient p : patients) {
            if (p.getType().equals("Emergency")) emergency++;
            else normal++;

            if (p.getStatus().equals("Waiting")) waiting++;
            else if (p.getStatus().equals("In Treatment")) inTreatment++;
            else if (p.getStatus().equals("Discharged")) discharged++;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("HAPS - Daily Report");
        alert.setHeaderText("Hospital Appointment Priority System");
        alert.setContentText(
                "Total Patients:       " + total +
                        "\nEmergency Patients:   " + emergency +
                        "\nNormal Patients:      " + normal +
                        "\n─────────────────────" +
                        "\nWaiting:              " + waiting +
                        "\nIn Treatment:         " + inTreatment +
                        "\nDischarged:           " + discharged
        );
        alert.showAndWait();
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hospital/login.fxml"));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            System.out.println("Error loading Login screen: " + e.getMessage());
        }
    }
}