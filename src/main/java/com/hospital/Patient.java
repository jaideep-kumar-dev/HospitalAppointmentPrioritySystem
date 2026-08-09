package com.hospital;

public abstract class Patient {

    private String patientId;
    private String name;
    private int age;
    private String gender;
    private String bloodGroup;
    private String phone;
    private String type;
    private String condition;
    private String caseType;
    private String arrivalTime;
    private String tokenNumber;
    private String doctor;
    private int priority;
    private String status;

    public Patient(String patientId, String name, int age, String gender,
                   String bloodGroup, String phone, String type,
                   String condition, String caseType, String arrivalTime, String tokenNumber,
                   String doctor, int priority, String status) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.type = type;
        this.condition = condition;
        this.caseType = caseType;
        this.arrivalTime = arrivalTime;
        this.tokenNumber = tokenNumber;
        this.doctor = doctor;
        this.priority = priority;
        this.status = status;
    }

    public abstract int getPriority();

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(String tokenNumber) { this.tokenNumber = tokenNumber; }

    public String getDoctor() { return doctor; }
    public void setDoctor(String doctor) { this.doctor = doctor; }

    public int getPriorityValue() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}