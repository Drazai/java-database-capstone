
package com.project.back_end.services;

import com.project.back_end.models.Prescription;
import com.project.back_end.repo.PrescriptionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PrescriptionService {

    private static final Logger logger =
            LoggerFactory.getLogger(PrescriptionService.class);

    private final PrescriptionRepository prescriptionRepository;

    // 1. Constructor Injection
    public PrescriptionService(
            PrescriptionRepository prescriptionRepository) {

        this.prescriptionRepository = prescriptionRepository;
    }

    // 2. Save Prescription
    @Transactional
    public ResponseEntity<Map<String, String>> savePrescription(
            Prescription prescription) {

        try {

            // Check whether a prescription already exists
            // for this appointment.
            Long appointmentId =
                    prescription.getAppointmentId();

            List<Prescription> existingPrescription =
                    prescriptionRepository.findByAppointmentId(appointmentId);

            if (existingPrescription != null && !existingPrescription.isEmpty()) {

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "message",
                                "Prescription already exists for this appointment"
                        ));
            }

            // Save the new prescription
            prescriptionRepository.save(prescription);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of("message", "Prescription saved"));

        } catch (Exception e) {

            logger.error("Error saving prescription", e);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Error saving prescription"
                    ));
        }
    }

    // 3. Get Prescription
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPrescription(
            Long appointmentId) {

        try {

            List<Prescription> prescription =
                    prescriptionRepository.findByAppointmentId(appointmentId);

           if (prescription == null || prescription.isEmpty()) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Prescription not found"
                        ));
            }

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of(
                            "prescription",
                            prescription
                    ));

        } catch (Exception e) {

            logger.error("Error retrieving prescription", e);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Error retrieving prescription"
                    ));
        }
    }
}

// package com.project.back_end.services;

// public class PrescriptionService {
    
//  // 1. **Add @Service Annotation**:
// //    - The `@Service` annotation marks this class as a Spring service component, allowing Spring's container to manage it.
// //    - This class contains the business logic related to managing prescriptions in the healthcare system.
// //    - Instruction: Ensure the `@Service` annotation is applied to mark this class as a Spring-managed service.

// // 2. **Constructor Injection for Dependencies**:
// //    - The `PrescriptionService` class depends on the `PrescriptionRepository` to interact with the database.
// //    - It is injected through the constructor, ensuring proper dependency management and enabling testing.
// //    - Instruction: Constructor injection is a good practice, ensuring that all necessary dependencies are available at the time of service initialization.

// // 3. **savePrescription Method**:
// //    - This method saves a new prescription to the database.
// //    - Before saving, it checks if a prescription already exists for the same appointment (using the appointment ID).
// //    - If a prescription exists, it returns a `400 Bad Request` with a message stating the prescription already exists.
// //    - If no prescription exists, it saves the new prescription and returns a `201 Created` status with a success message.
// //    - Instruction: Handle errors by providing appropriate status codes and messages, ensuring that multiple prescriptions for the same appointment are not saved.

// // 4. **getPrescription Method**:
// //    - Retrieves a prescription associated with a specific appointment based on the `appointmentId`.
// //    - If a prescription is found, it returns it within a map wrapped in a `200 OK` status.
// //    - If there is an error while fetching the prescription, it logs the error and returns a `500 Internal Server Error` status with an error message.
// //    - Instruction: Ensure that this method handles edge cases, such as no prescriptions found for the given appointment, by returning meaningful responses.

// // 5. **Exception Handling and Error Responses**:
// //    - Both methods (`savePrescription` and `getPrescription`) contain try-catch blocks to handle exceptions that may occur during database interaction.
// //    - If an error occurs, the method logs the error and returns an HTTP `500 Internal Server Error` response with a corresponding error message.
// //    - Instruction: Ensure that all potential exceptions are handled properly, and meaningful responses are returned to the client.


// }
