
package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private static final Logger logger =
            LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    // 1. Constructor injection
    public PatientService(
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            TokenService tokenService) {

        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // 2. Create a new patient
    @Transactional
    public int createPatient(Patient patient) {
        try {
            if (patient == null) {
                logger.error("Cannot create patient: patient data is null.");
                return 0;
            }

            patientRepository.save(patient);
            logger.info("Patient created successfully.");
            return 1;

        } catch (Exception e) {
            logger.error("Error creating patient: {}", e.getMessage(), e);
            return 0;
        }
    }

    // 3. Retrieve all appointments belonging to a patient
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getPatientAppointment(Long patientId) {
        try {
            List<Appointment> appointments =
                    appointmentRepository.findByPatientId(patientId);

            return appointments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error(
                    "Error retrieving appointments for patient {}: {}",
                    patientId, e.getMessage(), e);
            throw new RuntimeException(
                    "Unable to retrieve patient appointments.", e);
        }
    }

    // Alias used by the central Service class
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getAppointments(Long patientId) {
        return getPatientAppointment(patientId);
    }

    // 4. Filter appointments by condition
    // "past"   = status 1 (completed)
    // "future" = status 0 (scheduled)
    @Transactional(readOnly = true)
    public List<AppointmentDTO> filterByCondition(
            Long patientId, String condition) {

        try {
            int status = getStatusFromCondition(condition);

            List<Appointment> appointments =
                    appointmentRepository
                            .findByPatient_IdAndStatusOrderByAppointmentTimeAsc(
                                    patientId, status);

            return appointments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (IllegalArgumentException e) {
            logger.error("Invalid appointment condition: {}", condition);
            throw e;

        } catch (Exception e) {
            logger.error(
                    "Error filtering appointments by condition: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Unable to filter appointments by condition.", e);
        }
    }

    // 5. Filter appointments by doctor name
    @Transactional(readOnly = true)
    public List<AppointmentDTO> filterByDoctor(
            Long patientId, String name) {

        try {
            List<Appointment> appointments =
                    appointmentRepository
                            .filterByDoctorNameAndPatientId(name, patientId);

            return appointments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error(
                    "Error filtering appointments by doctor name: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Unable to filter appointments by doctor.", e);
        }
    }

    // 6. Filter appointments by doctor name and condition
    @Transactional(readOnly = true)
    public List<AppointmentDTO> filterByDoctorAndCondition(
            Long patientId, String name, String condition) {

        try {
            int status = getStatusFromCondition(condition);

            List<Appointment> appointments =
                    appointmentRepository
                            .filterByDoctorNameAndPatientIdAndStatus(
                                    name, patientId, status);

            return appointments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (IllegalArgumentException e) {
            logger.error("Invalid appointment condition: {}", condition);
            throw e;

        } catch (Exception e) {
            logger.error(
                    "Error filtering appointments by doctor and condition: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Unable to filter appointments by doctor and condition.",
                    e);
        }
    }

    // 7. Retrieve patient details using the authentication token
    @Transactional(readOnly = true)
    public Patient getPatientDetails(String token) {
        try {
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException(
                        "Authentication token is required.");
            }

            String email = tokenService.extractEmail(token);

            Patient patient = patientRepository.findByEmail(email);

            if (patient == null) {
                throw new IllegalArgumentException(
                        "Patient account could not be found.");
            }

            return patient;

        } catch (IllegalArgumentException e) {
            logger.error("Unable to retrieve patient details: {}",
                    e.getMessage());
            throw e;

        } catch (Exception e) {
            logger.error(
                    "Error retrieving patient details: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Unable to retrieve patient details.", e);
        }
    }

    // 8. Convert Appointment entity into AppointmentDTO
    private AppointmentDTO convertToDTO(Appointment appointment) {

        return new AppointmentDTO(
                appointment.getId(),

                appointment.getDoctor().getId(),
                appointment.getDoctor().getName(),

                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getPatient().getEmail(),
                appointment.getPatient().getPhone(),
                appointment.getPatient().getAddress(),

                appointment.getAppointmentTime(),
                appointment.getStatus()
        );
    }

    // Helper method to translate condition into appointment status
    private int getStatusFromCondition(String condition) {

        if (condition == null) {
            throw new IllegalArgumentException(
                    "Condition cannot be null.");
        }

        switch (condition.trim().toLowerCase()) {
            case "past":
                return 1;

            case "future":
                return 0;

            default:
                throw new IllegalArgumentException(
                        "Invalid condition. Use 'past' or 'future'.");
        }
    }
}

// package com.project.back_end.services;

// public class PatientService {
// // 1. **Add @Service Annotation**:
// //    - The `@Service` annotation is used to mark this class as a Spring service component. 
// //    - It will be managed by Spring's container and used for business logic related to patients and appointments.
// //    - Instruction: Ensure that the `@Service` annotation is applied above the class declaration.

// // 2. **Constructor Injection for Dependencies**:
// //    - The `PatientService` class has dependencies on `PatientRepository`, `AppointmentRepository`, and `TokenService`.
// //    - These dependencies are injected via the constructor to maintain good practices of dependency injection and testing.
// //    - Instruction: Ensure constructor injection is used for all the required dependencies.

// // 3. **createPatient Method**:
// //    - Creates a new patient in the database. It saves the patient object using the `PatientRepository`.
// //    - If the patient is successfully saved, the method returns `1`; otherwise, it logs the error and returns `0`.
// //    - Instruction: Ensure that error handling is done properly and exceptions are caught and logged appropriately.

// // 4. **getPatientAppointment Method**:
// //    - Retrieves a list of appointments for a specific patient, based on their ID.
// //    - The appointments are then converted into `AppointmentDTO` objects for easier consumption by the API client.
// //    - This method is marked as `@Transactional` to ensure database consistency during the transaction.
// //    - Instruction: Ensure that appointment data is properly converted into DTOs and the method handles errors gracefully.

// // 5. **filterByCondition Method**:
// //    - Filters appointments for a patient based on the condition (e.g., "past" or "future").
// //    - Retrieves appointments with a specific status (0 for future, 1 for past) for the patient.
// //    - Converts the appointments into `AppointmentDTO` and returns them in the response.
// //    - Instruction: Ensure the method correctly handles "past" and "future" conditions, and that invalid conditions are caught and returned as errors.

// // 6. **filterByDoctor Method**:
// //    - Filters appointments for a patient based on the doctor's name.
// //    - It retrieves appointments where the doctor’s name matches the given value, and the patient ID matches the provided ID.
// //    - Instruction: Ensure that the method correctly filters by doctor's name and patient ID and handles any errors or invalid cases.

// // 7. **filterByDoctorAndCondition Method**:
// //    - Filters appointments based on both the doctor's name and the condition (past or future) for a specific patient.
// //    - This method combines filtering by doctor name and appointment status (past or future).
// //    - Converts the appointments into `AppointmentDTO` objects and returns them in the response.
// //    - Instruction: Ensure that the filter handles both doctor name and condition properly, and catches errors for invalid input.

// // 8. **getPatientDetails Method**:
// //    - Retrieves patient details using the `tokenService` to extract the patient's email from the provided token.
// //    - Once the email is extracted, it fetches the corresponding patient from the `patientRepository`.
// //    - It returns the patient's information in the response body.
//     //    - Instruction: Make sure that the token extraction process works correctly and patient details are fetched properly based on the extracted email.

// // 9. **Handling Exceptions and Errors**:
// //    - The service methods handle exceptions using try-catch blocks and log any issues that occur. If an error occurs during database operations, the service responds with appropriate HTTP status codes (e.g., `500 Internal Server Error`).
// //    - Instruction: Ensure that error handling is consistent across the service, with proper logging and meaningful error messages returned to the client.

// // 10. **Use of DTOs (Data Transfer Objects)**:
// //    - The service uses `AppointmentDTO` to transfer appointment-related data between layers. This ensures that sensitive or unnecessary data (e.g., password or private patient information) is not exposed in the response.
// //    - Instruction: Ensure that DTOs are used appropriately to limit the exposure of internal data and only send the relevant fields to the client.



// }
