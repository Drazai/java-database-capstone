

package com.project.back_end.controllers;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.PrescriptionService;
import com.project.back_end.services.Service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("${api.path}prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final Service service;
    private final AppointmentService appointmentService;

    // 1. Constructor Injection
    public PrescriptionController(
            PrescriptionService prescriptionService,
            Service service,
            AppointmentService appointmentService) {

        this.prescriptionService = prescriptionService;
        this.service = service;
        this.appointmentService = appointmentService;
    }

    // 2. Save Prescription
    @PostMapping("/{token}")
    public ResponseEntity<?> savePrescription(
            @RequestBody Prescription prescription,
            @PathVariable String token) {

        // Validate the doctor's token.
        ResponseEntity<Map<String, String>> validation =
                service.validateToken(token, "doctor");

        if (!validation.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(validation.getStatusCode())
                    .body(validation.getBody());
        }

        // Check whether the appointment ID is provided.
        if (prescription.getAppointmentId() == null) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Appointment ID is required."));
        }

        // Save the prescription.
        ResponseEntity<Map<String, String>> result =
                prescriptionService.savePrescription(prescription);

        // Stop if prescription saving failed.
        if (!result.getStatusCode().is2xxSuccessful()) {
            return result;
        }

        // Update appointment status to 1 (completed).
        int statusResult = appointmentService.changeStatus(
                1, prescription.getAppointmentId());

        if (statusResult == 0) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Prescription saved, but appointment status could not be updated."
                    ));
        }

        return result;
    }

    // 3. Get Prescription
    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<?> getPrescription(
            @PathVariable Long appointmentId,
            @PathVariable String token) {

        // Validate the doctor's token.
        ResponseEntity<Map<String, String>> validation =
                service.validateToken(token, "doctor");

        if (!validation.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(validation.getStatusCode())
                    .body(validation.getBody());
        }

        // Retrieve the prescription.
        return prescriptionService.getPrescription(appointmentId);
    }
}
// package com.project.back_end.controllers;

// public class PrescriptionController {
    
// // 1. Set Up the Controller Class:
// //    - Annotate the class with `@RestController` to define it as a REST API controller.
// //    - Use `@RequestMapping("${api.path}prescription")` to set the base path for all prescription-related endpoints.
// //    - This controller manages creating and retrieving prescriptions tied to appointments.


// // 2. Autowire Dependencies:
// //    - Inject `PrescriptionService` to handle logic related to saving and fetching prescriptions.
// //    - Inject the shared `Service` class for token validation and role-based access control.
// //    - Inject `AppointmentService` to update appointment status after a prescription is issued.


// // 3. Define the `savePrescription` Method:
// //    - Handles HTTP POST requests to save a new prescription for a given appointment.
// //    - Accepts a validated `Prescription` object in the request body and a doctor’s token as a path variable.
// //    - Validates the token for the `"doctor"` role.
// //    - If the token is valid, updates the status of the corresponding appointment to reflect that a prescription has been added.
// //    - Delegates the saving logic to `PrescriptionService` and returns a response indicating success or failure.


// // 4. Define the `getPrescription` Method:
// //    - Handles HTTP GET requests to retrieve a prescription by its associated appointment ID.
// //    - Accepts the appointment ID and a doctor’s token as path variables.
// //    - Validates the token for the `"doctor"` role using the shared service.
// //    - If the token is valid, fetches the prescription using the `PrescriptionService`.
// //    - Returns the prescription details or an appropriate error message if validation fails.


// }
