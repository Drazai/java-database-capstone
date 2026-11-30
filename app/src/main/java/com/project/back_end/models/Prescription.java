package com.project.back_end.models;

// MongoDB imports
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// Validation imports
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Document(collection = "prescriptions")
public class Prescription {

    // MongoDB document ID
    @Id
    private String id;

    // Patient's full name
    @NotNull(message = "Patient name cannot be null")
    @Size(min = 3, max = 100,
          message = "Patient name must be between 3 and 100 characters")
    private String patientName;

    // Reference to the appointment ID in MySQL
    @NotNull(message = "Appointment ID cannot be null")
    private Long appointmentId;

    // Name of the prescribed medication
    @NotNull(message = "Medication cannot be null")
    @Size(min = 3, max = 100,
          message = "Medication name must be between 3 and 100 characters")
    private String medication;

    // Medication dosage details
    @NotNull(message = "Dosage cannot be null")
    @Size(min = 3, max = 20,
          message = "Dosage must be between 3 and 20 characters")
    private String dosage;

    // Optional notes from the doctor
    @Size(max = 200,
          message = "Doctor notes cannot exceed 200 characters")
    private String doctorNotes;

    // No-argument constructor
    public Prescription() {
    }

    // Parameterized constructor
    public Prescription(String patientName, Long appointmentId,
                        String medication, String dosage,
                        String doctorNotes) {
        this.patientName = patientName;
        this.appointmentId = appointmentId;
        this.medication = medication;
        this.dosage = dosage;
        this.doctorNotes = doctorNotes;
    }

    // Getter and Setter for id
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Getter and Setter for patientName
    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    // Getter and Setter for appointmentId
    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    // Getter and Setter for medication
    public String getMedication() {
        return medication;
    }

    public void setMedication(String medication) {
        this.medication = medication;
    }

    // Getter and Setter for dosage
    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    // Getter and Setter for doctorNotes
    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}