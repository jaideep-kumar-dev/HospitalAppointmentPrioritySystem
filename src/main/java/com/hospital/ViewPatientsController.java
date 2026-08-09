package com.hospital;

import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ViewPatientsController {

    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, String> idCol;
    @FXML private TableColumn<Patient, String> nameCol;
    @FXML private TableColumn<Patient, String> typeCol;
    @FXML private TableColumn<Patient, String> conditionCol;
    @FXML private TableColumn<Patient, String> caseTypeCol;
    @FXML private TableColumn<Patient, String> doctorCol;
    @FXML private TableColumn<Patient, String> statusCol;
    @FXML private TableColumn<Patient, String> tokenCol;
    @FXML private TableColumn<Patient, String> arrivalCol;
    @FXML private TextField searchField;
    @FXML private Label noPatientLabel;

    @FXML private VBox rightPanel;
    @FXML private Label panelTitleLabel;
    @FXML private VBox adminCaseSection;
    @FXML private ImageView caseImageView;
    @FXML private Label caseTypeNameLabel;
    @FXML private CheckBox checkInBox;
    @FXML private Label verifiedBadge;
    @FXML private VBox relativeInfoSection;
    @FXML private Label relNameLabel;
    @FXML private Label relStatusBadge;
    @FXML private Label relIdValue;
    @FXML private Label relTokenValue;
    @FXML private Label relTypeValue;
    @FXML private Label relConditionValue;
    @FXML private Label relCaseTypeValue;
    @FXML private Label relDoctorValue;
    @FXML private Label relArrivalValue;
    @FXML private Label checkedInBadge;
    @FXML private javafx.scene.control.Separator contactSeparator;
    @FXML private VBox contactSection;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private boolean relativeMode = false;
    private String relativePatientId = null; 
    private String currentPanelPatientId;

    private Map<String, String> caseImageMap = new HashMap<>();

    FileHandler fileHandler = new FileHandler();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        conditionCol.setCellValueFactory(new PropertyValueFactory<>("condition"));
        caseTypeCol.setCellValueFactory(new PropertyValueFactory<>("caseType"));
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctor"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        tokenCol.setCellValueFactory(new PropertyValueFactory<>("tokenNumber"));
        arrivalCol.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));

        patientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        caseImageMap.put("Road Accident", "/com/hospital/images/road_accident.png");
        caseImageMap.put("Heart Attack", "/com/hospital/images/heart_attack.png");
        caseImageMap.put("Fire Injury", "/com/hospital/images/fire_injury.png");
        caseImageMap.put("Stroke", "/com/hospital/images/stroke.png");
        caseImageMap.put("Fall Injury", "/com/hospital/images/fall_injury.png");

        patientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (relativeMode && newVal != null) {
                showRelativeDetails(newVal);
            }
        });

        loadTable();
    }

    public void loadTable() {
        ArrayList<Patient> patients = fileHandler.loadPatients();
        Collections.sort(patients, (a, b) -> a.getPriority() - b.getPriority());

        int checkedInCount = fileHandler.getCheckedInCount();
        checkedInBadge.setText("✅ Checked-In: " + checkedInCount);

        patientTable.setRowFactory(tv -> new TableRow<Patient>() {
            @Override
            protected void updateItem(Patient patient, boolean empty) {
                super.updateItem(patient, empty);
                if (patient == null || empty) {
                    setStyle("");
                } else if (patient.getType().equals("Emergency")) {
                    setStyle("-fx-background-color: #FFCDD2;");
                } else {
                    setStyle("");
                }
            }
        });

        ObservableList<Patient> list = FXCollections.observableArrayList(patients);
        patientTable.setItems(list);
        noPatientLabel.setVisible(patients.isEmpty());
    }

    @FXML
    public void handleSearch() {
        String keyword = searchField.getText().toLowerCase().trim();
        ArrayList<Patient> all = fileHandler.loadPatients();
        Collections.sort(all, (a, b) -> a.getPriority() - b.getPriority());

        ObservableList<Patient> filtered = FXCollections.observableArrayList();
        for (Patient p : all) {
            
            if (relativeMode && relativePatientId != null) {
                if (p.getPatientId().equals(relativePatientId) &&
                        p.getName().toLowerCase().contains(keyword)) {
                    filtered.add(p);
                }
            } else {
                if (p.getName().toLowerCase().contains(keyword)) {
                    filtered.add(p);
                }
            }
        }

        patientTable.setItems(filtered);
        noPatientLabel.setVisible(filtered.isEmpty());
    }

    @FXML
    public void handleUpdate(ActionEvent event) {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setContentText("Please select a patient to update!");
            alert.showAndWait();
            return;
        }

        if (selected.getType().equals("Emergency")) {
            showCaseOverview(selected);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Complete Profile");
            dialog.setHeaderText("Update Emergency Patient: " + selected.getName());
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.getDialogPane().setStyle("-fx-background-color: white; -fx-font-size: 12px;");
            dialog.getDialogPane().setPrefWidth(380);

            String fieldStyle = "-fx-padding: 9; -fx-font-size: 13px; -fx-background-radius: 8; " +
                    "-fx-border-color: #90CAF9; -fx-border-radius: 8; -fx-border-width: 1.5; -fx-pref-width: 320;";
            String labelStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;";

            TextField nameField = new TextField(selected.getName());
            nameField.setStyle(fieldStyle);
            TextField ageField = new TextField(String.valueOf(selected.getAge()));
            ageField.setStyle(fieldStyle);
            ComboBox<String> bloodBox = new ComboBox<>();
            bloodBox.getItems().addAll("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-");
            bloodBox.setValue(selected.getBloodGroup());
            bloodBox.setStyle(fieldStyle);
            TextField phoneField = new TextField(selected.getPhone());
            phoneField.setStyle(fieldStyle);
            ComboBox<String> doctorBox = new ComboBox<>();
            doctorBox.getItems().addAll("Dr. Ali Ahmed", "Dr. Sara Khan", "Dr. Usman Malik", "Dr. Ayesha Raza", "Dr. Hassan Ali");
            doctorBox.setValue(selected.getDoctor());
            doctorBox.setStyle(fieldStyle);
            ComboBox<String> statusBox = new ComboBox<>();
            statusBox.getItems().addAll("Waiting", "In Treatment", "Discharged");
            statusBox.setValue(selected.getStatus());
            statusBox.setStyle(fieldStyle);

            Label nameLbl = new Label("Name:"); nameLbl.setStyle(labelStyle);
            Label ageLbl = new Label("Age:"); ageLbl.setStyle(labelStyle);
            Label bloodLbl = new Label("Blood Group:"); bloodLbl.setStyle(labelStyle);
            Label phoneLbl = new Label("Phone:"); phoneLbl.setStyle(labelStyle);
            Label doctorLbl = new Label("Doctor:"); doctorLbl.setStyle(labelStyle);
            Label statusLbl = new Label("Status:"); statusLbl.setStyle(labelStyle);

            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(10);
            vbox.setStyle("-fx-padding: 15;");
            vbox.getChildren().addAll(
                    nameLbl, nameField,
                    ageLbl, ageField,
                    bloodLbl, bloodBox,
                    phoneLbl, phoneField,
                    doctorLbl, doctorBox,
                    statusLbl, statusBox
            );
            dialog.getDialogPane().setContent(vbox);

            Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okBtn.setStyle("-fx-background-color: #1A3C5E; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 22 8 22; -fx-background-radius: 6; -fx-cursor: hand;");
            Button cancelBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
            cancelBtn.setStyle("-fx-background-color: #90A4AE; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 22 8 22; -fx-background-radius: 6; -fx-cursor: hand;");

            dialog.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    try {
                        selected.setName(nameField.getText().trim());
                        selected.setAge(Integer.parseInt(ageField.getText().trim()));
                        selected.setBloodGroup(bloodBox.getValue());
                        selected.setPhone(phoneField.getText().trim());
                        selected.setDoctor(doctorBox.getValue());
                        selected.setStatus(statusBox.getValue());
                        fileHandler.updatePatient(selected);
                        loadTable();
                    } catch (NumberFormatException e) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText("Age must be a number!");
                        alert.showAndWait();
                    }
                }
            });

        } else {
            rightPanel.setVisible(false);
            rightPanel.setManaged(false);

            ComboBox<String> statusBox = new ComboBox<>();
            statusBox.getItems().addAll("Waiting", "In Treatment", "Discharged");
            statusBox.setValue(selected.getStatus());
            statusBox.setStyle("-fx-padding: 9; -fx-font-size: 13px; -fx-background-radius: 8; " +
                    "-fx-border-color: #90CAF9; -fx-border-radius: 8; -fx-border-width: 1.5; -fx-pref-width: 280;");

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Update Status");
            dialog.setHeaderText("Update Status: " + selected.getName());
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.getDialogPane().setStyle("-fx-background-color: white; -fx-font-size: 12px;");
            dialog.getDialogPane().setPrefWidth(340);

            Label statusLbl = new Label("Select Status:");
            statusLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;");

            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(10);
            vbox.setStyle("-fx-padding: 15;");
            vbox.getChildren().addAll(statusLbl, statusBox);
            dialog.getDialogPane().setContent(vbox);

            Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okBtn.setStyle("-fx-background-color: #1A3C5E; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 22 8 22; -fx-background-radius: 6; -fx-cursor: hand;");
            Button cancelBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
            cancelBtn.setStyle("-fx-background-color: #90A4AE; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 22 8 22; -fx-background-radius: 6; -fx-cursor: hand;");

            dialog.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    selected.setStatus(statusBox.getValue());
                    fileHandler.updatePatient(selected);
                    loadTable();
                }
            });
        }
    }

    @FXML
    public void handleDelete(ActionEvent event) {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setContentText("Please select a patient to delete!");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Patient");
        confirm.setContentText("Are you sure you want to delete: " + selected.getName() + "?");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                fileHandler.deletePatient(selected.getPatientId());
                loadTable();
            }
        });
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            String target = relativeMode ? "/com/hospital/login.fxml" : "/com/hospital/Dashboard.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(target));
            Parent root = loader.load();
            Scene currentScene = ((Node) event.getSource()).getScene();
            currentScene.setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showCaseOverview(Patient patient) {
        String caseType = patient.getCaseType();
        String imagePath = caseImageMap.get(caseType);

        if (imagePath != null) {
            try {
                java.io.InputStream stream = getClass().getResourceAsStream(imagePath);
                if (stream != null) {
                    Image image = new Image(stream);
                    caseImageView.setImage(image);
                } else {
                    caseImageView.setImage(null);
                    System.out.println("Image not found: " + imagePath);
                }
            } catch (Exception e) {
                caseImageView.setImage(null);
                System.out.println("Error loading image: " + e.getMessage());
            }
        }

        caseTypeNameLabel.setText(caseType);
        currentPanelPatientId = patient.getPatientId();

        boolean alreadyChecked = fileHandler.isCheckedIn(patient.getPatientId());
        checkInBox.setSelected(alreadyChecked);
        verifiedBadge.setVisible(alreadyChecked);
        verifiedBadge.setManaged(alreadyChecked);

        panelTitleLabel.setText("PATIENT OVERVIEW");
        adminCaseSection.setVisible(true);
        adminCaseSection.setManaged(true);
        relativeInfoSection.setVisible(false);
        relativeInfoSection.setManaged(false);
        contactSection.setVisible(false);
        contactSection.setManaged(false);
        contactSeparator.setVisible(false);
        contactSeparator.setManaged(false);

        rightPanel.setVisible(true);
        rightPanel.setManaged(true);
    }

    private void showRelativeDetails(Patient patient) {
        relNameLabel.setText(patient.getName());

        String status = patient.getStatus();
        relStatusBadge.setText(status);
        String color;
        if (status.equals("Waiting")) {
            color = "#F9A825";
        } else if (status.equals("In Treatment")) {
            color = "#1976D2";
        } else {
            color = "#2E7D32";
        }
        relStatusBadge.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white; " +
                "-fx-padding: 5 14 5 14; -fx-background-radius: 14; -fx-background-color: " + color + ";");

        relIdValue.setText(patient.getPatientId());
        relTokenValue.setText(patient.getTokenNumber());
        relTypeValue.setText(patient.getType());
        relConditionValue.setText(patient.getCondition());
        relCaseTypeValue.setText(patient.getCaseType());
        relDoctorValue.setText(patient.getDoctor());
        relArrivalValue.setText(patient.getArrivalTime());

        panelTitleLabel.setText("PATIENT OVERVIEW");
        adminCaseSection.setVisible(false);
        adminCaseSection.setManaged(false);
        relativeInfoSection.setVisible(true);
        relativeInfoSection.setManaged(true);
        contactSection.setVisible(true);
        contactSection.setManaged(true);
        contactSeparator.setVisible(true);
        contactSeparator.setManaged(true);

        rightPanel.setVisible(true);
        rightPanel.setManaged(true);
    }

    @FXML
    public void handleCheckIn() {
        boolean checked = checkInBox.isSelected();
        verifiedBadge.setVisible(checked);
        verifiedBadge.setManaged(checked);

        if (currentPanelPatientId != null) {
            fileHandler.setCheckedIn(currentPanelPatientId, checked);
            int count = fileHandler.getCheckedInCount();
            checkedInBadge.setText("✅ Checked-In: " + count);
        }
    }

    
    public void setRelativeMode(boolean mode, String patientId) {
        relativeMode = mode;
        relativePatientId = patientId;
        if (relativeMode) {
            updateButton.setVisible(false);
            updateButton.setManaged(false);
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
            checkedInBadge.setVisible(false);
            checkedInBadge.setManaged(false);

            
            ArrayList<Patient> all = fileHandler.loadPatients();
            ObservableList<Patient> filtered = FXCollections.observableArrayList();
            for (Patient p : all) {
                if (p.getPatientId().equalsIgnoreCase(relativePatientId)) {
                    filtered.add(p);
                    break;
                }
            }
            patientTable.setItems(filtered);
            noPatientLabel.setVisible(filtered.isEmpty());

            
            if (!filtered.isEmpty()) {
                patientTable.getSelectionModel().selectFirst();
                showRelativeDetails(filtered.get(0));
            }
        }
    }
}
