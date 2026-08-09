package com.hospital;

public class EmergencyPatient extends Patient {

    public EmergencyPatient(String patientId, String name, int age, String gender,
                            String bloodGroup, String phone, String type,
                            String condition, String caseType, String arrivalTime,
                            String  tokenNumber, String doctor, int priority, String status) {
        super(patientId, name, age, gender, bloodGroup, phone, type,
                condition, caseType, arrivalTime, tokenNumber, doctor, priority, status);
    }

    @Override
    public int getPriority() {
        return 1;
    }
}