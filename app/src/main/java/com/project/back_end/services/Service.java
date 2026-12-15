
package com.project.back_end.services;

import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;

import com.project.back_end.DTO.Login;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@org.springframework.stereotype.Service
public class Service {

    // 1. Dependencies
    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    // 2. Constructor Injection
    public Service(
            TokenService tokenService,
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            DoctorService doctorService,
            PatientService patientService) {

        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    // 3. Validate Token
    public ResponseEntity<Map<String, String>> validateToken(
            String token, String user) {

        Map<String, String> response = new HashMap<>();

        try {
            if (tokenService.validateToken(token, user)) {
                response.put("message", "Token is valid.");
                return ResponseEntity.ok(response);
            }

            response.put("message", "Invalid or expired token.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

        } catch (Exception e) {
            response.put("message", "Invalid or expired token.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // 4. Validate Admin Login
    public ResponseEntity<Map<String, String>> validateAdmin(
            Admin receivedAdmin) {

        Map<String, String> response = new HashMap<>();

        try {
            Admin admin = adminRepository.findByUsername(
                    receivedAdmin.getUsername());

            if (admin == null ||
                    !admin.getPassword().equals(receivedAdmin.getPassword())) {

                response.put("message", "Invalid username or password.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            String token = tokenService.generateToken(admin.getUsername());

            response.put("message", "Admin login successful.");
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("message", "An error occurred during admin login.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // 5. Filter Doctors
    public Map<String, Object> filterDoctor(
            String name, String specialty, String time) {

        Map<String, Object> response = new HashMap<>();

        List<Doctor> doctors;

        boolean hasName = name != null && !name.trim().isEmpty()
                && !name.equalsIgnoreCase("null");

        boolean hasSpecialty = specialty != null
                && !specialty.trim().isEmpty()
                && !specialty.equalsIgnoreCase("null");

        boolean hasTime = time != null
                && !time.trim().isEmpty()
                && !time.equalsIgnoreCase("null");

        if (hasName && hasSpecialty && hasTime) {

            doctors = doctorService.filterDoctorsByNameSpecilityandTime(
                    name, specialty, time);

        } else if (hasName && hasSpecialty) {

            doctors = doctorService.filterDoctorByNameAndSpecility(
                    name, specialty);

        } else if (hasName && hasTime) {

            doctors = doctorService.filterDoctorByNameAndTime(
                    name, time);

        } else if (hasSpecialty && hasTime) {

            doctors = doctorService.filterDoctorByTimeAndSpecility(
                    time, specialty);

        } else if (hasName) {

            doctors = doctorService.findDoctorByName(name);

        } else if (hasSpecialty) {

            doctors = doctorService.filterDoctorBySpecility(specialty);

        } else if (hasTime) {

            doctors = doctorService.filterDoctorsByTime(time);

        } else {

            doctors = doctorService.getDoctors();
        }

        response.put("doctors", doctors);

        return response;
    }

    // 6. Validate Appointment
    public int validateAppointment(Appointment appointment) {

        try {
            if (appointment == null ||
                    appointment.getDoctor() == null ||
                    appointment.getAppointmentTime() == null) {
                return 0;
            }

            Long doctorId = appointment.getDoctor().getId();

            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

            if (doctor == null) {
                return -1;
            }

            LocalDate appointmentDate =
                    appointment.getAppointmentTime().toLocalDate();

            LocalTime requestedTime =
                    appointment.getAppointmentTime().toLocalTime();

            List<String> availableSlots =
                    doctorService.getDoctorAvailability(
                            doctorId, appointmentDate);

            if (availableSlots == null) {
                return 0;
            }

            String requestedTimeString =
                    requestedTime.toString().substring(0, 5);

            for (String slot : availableSlots) {

                if (slot != null && slot.startsWith(requestedTimeString + "-")) {
                    return 1;
                }
            }

            return 0;

        } catch (Exception e) {
            return 0;
        }
    }

    // 7. Validate Patient Registration
    public boolean validatePatient(Patient patient) {

        try {
            Patient existingPatient =
                    patientRepository.findByEmailOrPhone(
                            patient.getEmail(), patient.getPhone());

            return existingPatient == null;

        } catch (Exception e) {
            return false;
        }
    }

    // 8. Validate Patient Login
    public ResponseEntity<Map<String, String>> validatePatientLogin( Login login) {

        Map<String, String> response = new HashMap<>();

        try {
            Patient patient =
                    patientRepository.findByEmail(login.getIdentifier());

            if (patient == null ||
                    !patient.getPassword().equals(login.getPassword())) {

                response.put("message", "Invalid email or password.");

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            String token = tokenService.generateToken(patient.getEmail());

            response.put("message", "Patient login successful.");
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("message", "An error occurred during patient login.");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // 9. Filter Patient Appointments
    public ResponseEntity<Map<String, Object>> filterPatient(
            String condition, String name, String token) {

        Map<String, Object> response = new HashMap<>();

        try {
            String email = tokenService.extractEmail(token);

            Patient patient = patientRepository.findByEmail(email);

            if (patient == null) {
                response.put("message", "Patient not found.");

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(response);
            }

            boolean hasCondition = condition != null
                    && !condition.trim().isEmpty()
                    && !condition.equalsIgnoreCase("null");

            boolean hasName = name != null
                    && !name.trim().isEmpty()
                    && !name.equalsIgnoreCase("null");

            Object appointments;

            if (hasCondition && hasName) {

                appointments = patientService.filterByDoctorAndCondition(
                        patient.getId(), name, condition);

            } else if (hasCondition) {

                appointments = patientService.filterByCondition(
                        patient.getId(), condition);

            } else if (hasName) {

                appointments = patientService.filterByDoctor(
                        patient.getId(), name);

            } else {

                appointments = patientService.getAppointments(
                        patient.getId());
            }

            response.put("appointments", appointments);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("message", "Unable to retrieve patient appointments.");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}

// package com.project.back_end.services;

// public class Service {
// // 1. **@Service Annotation**
// // The @Service annotation marks this class as a service component in Spring. This allows Spring to automatically detect it through component scanning
// // and manage its lifecycle, enabling it to be injected into controllers or other services using @Autowired or constructor injection.

// // 2. **Constructor Injection for Dependencies**
// // The constructor injects all required dependencies (TokenService, Repositories, and other Services). This approach promotes loose coupling, improves testability,
// // and ensures that all required dependencies are provided at object creation time.

// // 3. **validateToken Method**
// // This method checks if the provided JWT token is valid for a specific user. It uses the TokenService to perform the validation.
// // If the token is invalid or expired, it returns a 401 Unauthorized response with an appropriate error message. This ensures security by preventing
// // unauthorized access to protected resources.

// // 4. **validateAdmin Method**
// // This method validates the login credentials for an admin user.
// // - It first searches the admin repository using the provided username.
// // - If an admin is found, it checks if the password matches.
// // - If the password is correct, it generates and returns a JWT token (using the admin’s username) with a 200 OK status.
// // - If the password is incorrect, it returns a 401 Unauthorized status with an error message.
// // - If no admin is found, it also returns a 401 Unauthorized.
// // - If any unexpected error occurs during the process, a 500 Internal Server Error response is returned.
// // This method ensures that only valid admin users can access secured parts of the system.

// // 5. **filterDoctor Method**
// // This method provides filtering functionality for doctors based on name, specialty, and available time slots.
// // - It supports various combinations of the three filters.
// // - If none of the filters are provided, it returns all available doctors.
// // This flexible filtering mechanism allows the frontend or consumers of the API to search and narrow down doctors based on user criteria.

// // 6. **validateAppointment Method**
// // This method validates if the requested appointment time for a doctor is available.
// // - It first checks if the doctor exists in the repository.
// // - Then, it retrieves the list of available time slots for the doctor on the specified date.
// // - It compares the requested appointment time with the start times of these slots.
// // - If a match is found, it returns 1 (valid appointment time).
// // - If no matching time slot is found, it returns 0 (invalid).
// // - If the doctor doesn’t exist, it returns -1.
// // This logic prevents overlapping or invalid appointment bookings.

// // 7. **validatePatient Method**
// // This method checks whether a patient with the same email or phone number already exists in the system.
// // - If a match is found, it returns false (indicating the patient is not valid for new registration).
// // - If no match is found, it returns true.
// // This helps enforce uniqueness constraints on patient records and prevent duplicate entries.

// // 8. **validatePatientLogin Method**
// // This method handles login validation for patient users.
// // - It looks up the patient by email.
// // - If found, it checks whether the provided password matches the stored one.
// // - On successful validation, it generates a JWT token and returns it with a 200 OK status.
// // - If the password is incorrect or the patient doesn't exist, it returns a 401 Unauthorized with a relevant error.
// // - If an exception occurs, it returns a 500 Internal Server Error.
// // This method ensures only legitimate patients can log in and access their data securely.

// // 9. **filterPatient Method**
// // This method filters a patient's appointment history based on condition and doctor name.
// // - It extracts the email from the JWT token to identify the patient.
// // - Depending on which filters (condition, doctor name) are provided, it delegates the filtering logic to PatientService.
// // - If no filters are provided, it retrieves all appointments for the patient.
// // This flexible method supports patient-specific querying and enhances user experience on the client side.


// }
