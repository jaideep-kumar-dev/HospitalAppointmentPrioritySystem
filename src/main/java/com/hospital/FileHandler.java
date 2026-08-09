package com.hospital;

import java.io.*;
import java.util.ArrayList;

public class FileHandler {

    private static final String FILE_NAME = "patients.txt";
    private static final String CREDENTIALS_FILE = "credentials.txt";
    private static final String RELATIVES_FILE = "relatives.txt";
    private static final String CHECKINS_FILE = "checkins.txt";

    public boolean checkLogin(String username, String password) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(CREDENTIALS_FILE));
            String line = br.readLine();
            br.close();
            if (line != null) {
                String[] data = line.split(",");
                return data[0].equals(username) && data[1].equals(password);
            }
        } catch (IOException e) {
            System.out.println("Error reading credentials: " + e.getMessage());
        }
        return false;
    }

    public boolean checkSecurityAnswer(String answer) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(CREDENTIALS_FILE));
            String line = br.readLine();
            br.close();
            if (line != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    return data[2].equals(answer);
                }
            }
        } catch (IOException e) {
            System.out.println("Error checking security answer: " + e.getMessage());
        }
        return false;
    }

    public void resetPassword(String newPassword) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(CREDENTIALS_FILE));
            String line = br.readLine();
            br.close();

            if (line != null) {
                String[] data = line.split(",");
                String username = data[0];
                String securityAnswer = data.length == 3 ? data[2] : "";

                FileWriter fw = new FileWriter(CREDENTIALS_FILE, false);
                BufferedWriter bw = new BufferedWriter(fw);
                bw.write(username + "," + newPassword + "," + securityAnswer);
                bw.close();
            }
        } catch (IOException e) {
            System.out.println("Error resetting password: " + e.getMessage());
        }
    }

    public boolean isUsernameTaken(String username) {
        try {
            File file = new File(RELATIVES_FILE);
            if (!file.exists()) return false;
            BufferedReader br = new BufferedReader(new FileReader(RELATIVES_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4 && data[0].equals(username)) {
                    br.close();
                    return true;
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error checking username: " + e.getMessage());
        }
        return false;
    }

    public void saveRelative(Relative relative) {
        try {
            FileWriter fw = new FileWriter(RELATIVES_FILE, true);
            BufferedWriter bw = new BufferedWriter(fw);
            String line = relative.getUsername() + "," +
                    relative.getPassword() + "," +
                    relative.getPhone() + "," +
                    relative.getEmail() + "," +
                    relative.getPatientId(); 
            bw.write(line);
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving relative: " + e.getMessage());
        }
    }

    public boolean checkRelativeLogin(String username, String password) {
        try {
            File file = new File(RELATIVES_FILE);
            if (!file.exists()) return false;
            BufferedReader br = new BufferedReader(new FileReader(RELATIVES_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4 && data[0].equals(username) && data[1].equals(password)) {
                    br.close();
                    return true;
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error checking relative login: " + e.getMessage());
        }
        return false;
    }

    
    public String getRelativePatientId(String username) {
        try {
            File file = new File(RELATIVES_FILE);
            if (!file.exists()) return null;
            BufferedReader br = new BufferedReader(new FileReader(RELATIVES_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 5 && data[0].equals(username)) {
                    br.close();
                    return data[4];
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error getting relative patient ID: " + e.getMessage());
        }
        return null;
    }

    public boolean isCheckedIn(String patientId) {
        try {
            File file = new File(CHECKINS_FILE);
            if (!file.exists()) return false;
            BufferedReader br = new BufferedReader(new FileReader(CHECKINS_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 2 && data[0].equals(patientId)) {
                    br.close();
                    return Boolean.parseBoolean(data[1]);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error reading check-in status: " + e.getMessage());
        }
        return false;
    }

    public void setCheckedIn(String patientId, boolean checked) {
        try {
            ArrayList<String> lines = new ArrayList<>();
            boolean found = false;
            File file = new File(CHECKINS_FILE);

            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(CHECKINS_FILE));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length == 2 && data[0].equals(patientId)) {
                        lines.add(patientId + "," + checked);
                        found = true;
                    } else {
                        lines.add(line);
                    }
                }
                br.close();
            }

            if (!found) lines.add(patientId + "," + checked);

            FileWriter fw = new FileWriter(CHECKINS_FILE, false);
            BufferedWriter bw = new BufferedWriter(fw);
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving check-in status: " + e.getMessage());
        }
    }

    public int getCheckedInCount() {
        int count = 0;
        try {
            File file = new File(CHECKINS_FILE);
            if (!file.exists()) return 0;
            BufferedReader br = new BufferedReader(new FileReader(CHECKINS_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 2 && data[1].trim().equals("true")) count++;
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error reading checked-in count: " + e.getMessage());
        }
        return count;
    }

    public void savePatient(Patient patient) {
        try {
            FileWriter fw = new FileWriter(FILE_NAME, true);
            BufferedWriter bw = new BufferedWriter(fw);
            String line = patient.getPatientId() + "," +
                    patient.getName() + "," +
                    patient.getAge() + "," +
                    patient.getGender() + "," +
                    patient.getBloodGroup() + "," +
                    patient.getPhone() + "," +
                    patient.getType() + "," +
                    patient.getCondition() + "," +
                    patient.getCaseType() + "," +
                    patient.getArrivalTime() + "," +
                    patient.getTokenNumber() + "," +
                    patient.getDoctor() + "," +
                    patient.getPriorityValue() + "," +
                    patient.getStatus();
            bw.write(line);
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving patient: " + e.getMessage());
        }
    }

    public ArrayList<Patient> loadPatients() {
        ArrayList<Patient> patients = new ArrayList<>();
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) return patients;
            BufferedReader br = new BufferedReader(new FileReader(FILE_NAME));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 14) {
                    String patientId = data[0];
                    String name = data[1];
                    int age = Integer.parseInt(data[2]);
                    String gender = data[3];
                    String bloodGroup = data[4];
                    String phone = data[5];
                    String type = data[6];
                    String condition = data[7];
                    String caseType = data[8];
                    String arrivalTime = data[9];
                    String tokenNumber = data[10];
                    String doctor = data[11];
                    int priority = Integer.parseInt(data[12]);
                    String status = data[13];

                    if (type.equals("Emergency")) {
                        patients.add(new EmergencyPatient(patientId, name, age,
                                gender, bloodGroup, phone, type, condition,
                                caseType, arrivalTime, tokenNumber, doctor, priority, status));
                    } else {
                        patients.add(new NormalPatient(patientId, name, age,
                                gender, bloodGroup, phone, type, condition,
                                caseType, arrivalTime, tokenNumber, doctor, priority, status));
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading patients: " + e.getMessage());
        }
        return patients;
    }

    public void deletePatient(String patientId) {
        try {
            ArrayList<Patient> patients = loadPatients();
            FileWriter fw = new FileWriter(FILE_NAME, false);
            BufferedWriter bw = new BufferedWriter(fw);
            for (Patient p : patients) {
                if (!p.getPatientId().equals(patientId)) {
                    String line = p.getPatientId() + "," +
                            p.getName() + "," +
                            p.getAge() + "," +
                            p.getGender() + "," +
                            p.getBloodGroup() + "," +
                            p.getPhone() + "," +
                            p.getType() + "," +
                            p.getCondition() + "," +
                            p.getCaseType() + "," +
                            p.getArrivalTime() + "," +
                            p.getTokenNumber() + "," +
                            p.getDoctor() + "," +
                            p.getPriorityValue() + "," +
                            p.getStatus();
                    bw.write(line);
                    bw.newLine();
                }
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error deleting patient: " + e.getMessage());
        }

        try {
            File file = new File(CHECKINS_FILE);
            if (!file.exists()) return;

            ArrayList<String> remaining = new ArrayList<>();
            BufferedReader br = new BufferedReader(new FileReader(CHECKINS_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 2 && !data[0].equals(patientId)) remaining.add(line);
            }
            br.close();

            FileWriter fw2 = new FileWriter(CHECKINS_FILE, false);
            BufferedWriter bw2 = new BufferedWriter(fw2);
            for (String l : remaining) {
                bw2.write(l);
                bw2.newLine();
            }
            bw2.close();
        } catch (IOException e) {
            System.out.println("Error cleaning checkins: " + e.getMessage());
        }
    }

    public void updatePatient(Patient updatedPatient) {
        try {
            ArrayList<Patient> patients = loadPatients();
            FileWriter fw = new FileWriter(FILE_NAME, false);
            BufferedWriter bw = new BufferedWriter(fw);
            for (Patient p : patients) {
                if (p.getPatientId().equals(updatedPatient.getPatientId())) {
                    String line = updatedPatient.getPatientId() + "," +
                            updatedPatient.getName() + "," +
                            updatedPatient.getAge() + "," +
                            updatedPatient.getGender() + "," +
                            updatedPatient.getBloodGroup() + "," +
                            updatedPatient.getPhone() + "," +
                            updatedPatient.getType() + "," +
                            updatedPatient.getCondition() + "," +
                            updatedPatient.getCaseType() + "," +
                            updatedPatient.getArrivalTime() + "," +
                            updatedPatient.getTokenNumber() + "," +
                            updatedPatient.getDoctor() + "," +
                            updatedPatient.getPriority() + "," +
                            updatedPatient.getStatus();
                    bw.write(line);
                } else {
                    String line = p.getPatientId() + "," +
                            p.getName() + "," +
                            p.getAge() + "," +
                            p.getGender() + "," +
                            p.getBloodGroup() + "," +
                            p.getPhone() + "," +
                            p.getType() + "," +
                            p.getCondition() + "," +
                            p.getCaseType() + "," +
                            p.getArrivalTime() + "," +
                            p.getTokenNumber() + "," +
                            p.getDoctor() + "," +
                            p.getPriorityValue() + "," +
                            p.getStatus();
                    bw.write(line);
                }
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error updating patient: " + e.getMessage());
        }
    }
}
