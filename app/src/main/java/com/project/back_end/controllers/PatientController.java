
package com.project.back_end.controllers;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final Service service;

    // 1. Constructor Injection
    public PatientController(
            PatientService patientService,
            Service service) {

        this.patientService = patientService;
        this.service = service;
    }

    // 2. Get Patient Details
    @GetMapping("/{token}")
    public ResponseEntity<?> getPatient(
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> validation =
                service.validateToken(token, "patient");

        if (!validation.getStatusCode().is2xxSuccessful()) {
            return validation;
        }

        try {
            Patient patient = patientService.getPatientDetails(token);

            return ResponseEntity.ok(patient);

        } catch (Exception e) {

            Map<String, String> response = new HashMap<>();
            response.put("message", "Unable to retrieve patient details.");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }
    }

    // 3. Create Patient Account
    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(
            @RequestBody Patient patient) {

        Map<String, String> response = new HashMap<>();

        // Check whether the email or phone number already exists.
        if (!service.validatePatient(patient)) {

            response.put("message",
                    "Patient email or phone number already exists.");

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(response);
        }

        int result = patientService.createPatient(patient);

        if (result == 1) {

            response.put("message", "Patient registered successfully.");

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);
        }

        response.put("message", "Unable to register patient.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // 4. Patient Login
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody Login login) {

        return service.validatePatientLogin(login);
    }

    // 5. Get Patient Appointments
    @GetMapping("/appointments/{user}/{patientId}/{token}")
    public ResponseEntity<?> getPatientAppointment(
            @PathVariable String user,
            @PathVariable Long patientId,
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> validation =
                service.validateToken(token, user);

        if (!validation.getStatusCode().is2xxSuccessful()) {
            return validation;
        }

        try {
            List<AppointmentDTO> appointments =
                    patientService.getPatientAppointment(patientId);

            Map<String, Object> response = new HashMap<>();
            response.put("appointments", appointments);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            Map<String, String> response = new HashMap<>();
            response.put("message",
                    "Unable to retrieve patient appointments.");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // 6. Filter Patient Appointments
    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<?> filterPatientAppointment(
            @PathVariable String condition,
            @PathVariable String name,
            @PathVariable String token) {

        ResponseEntity<Map<String, String>> validation =
                service.validateToken(token, "patient");

        if (!validation.getStatusCode().is2xxSuccessful()) {
            return validation;
        }

        return service.filterPatient(condition, name, token);
    }
}

// package com.project.back_end.controllers;

// public class PatientController {

// // 1. Set Up the Controller Class:
// //    - Annotate the class with `@RestController` to define it as a REST API controller for patient-related operations.
// //    - Use `@RequestMapping("/patient")` to prefix all endpoints with `/patient`, grouping all patient functionalities under a common route.


// // 2. Autowire Dependencies:
// //    - Inject `PatientService` to handle patient-specific logic such as creation, retrieval, and appointments.
// //    - Inject the shared `Service` class for tasks like token validation and login authentication.


// // 3. Define the `getPatient` Method:
// //    - Handles HTTP GET requests to retrieve patient details using a token.
// //    - Validates the token for the `"patient"` role using the shared service.
// //    - If the token is valid, returns patient information; otherwise, returns an appropriate error message.


// // 4. Define the `createPatient` Method:
// //    - Handles HTTP POST requests for patient registration.
// //    - Accepts a validated `Patient` object in the request body.
// //    - First checks if the patient already exists using the shared service.
// //    - If validation passes, attempts to create the patient and returns success or error messages based on the outcome.


// // 5. Define the `login` Method:
// //    - Handles HTTP POST requests for patient login.
// //    - Accepts a `Login` DTO containing email/username and password.
// //    - Delegates authentication to the `validatePatientLogin` method in the shared service.
// //    - Returns a response with a token or an error message depending on login success.


// // 6. Define the `getPatientAppointment` Method:
// //    - Handles HTTP GET requests to fetch appointment details for a specific patient.
// //    - Requires the patient ID, token, and user role as path variables.
// //    - Validates the token using the shared service.
// //    - If valid, retrieves the patient's appointment data from `PatientService`; otherwise, returns a validation error.


// // 7. Define the `filterPatientAppointment` Method:
// //    - Handles HTTP GET requests to filter a patient's appointments based on specific conditions.
// //    - Accepts filtering parameters: `condition`, `name`, and a token.
// //    - Token must be valid for a `"patient"` role.
// //    - If valid, delegates filtering logic to the shared service and returns the filtered result.



// }


