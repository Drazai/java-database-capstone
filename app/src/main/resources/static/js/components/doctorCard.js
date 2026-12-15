/*
 * doctorCard.js
 *
 * Creates and returns a reusable doctor information card.
 */

// 1. Import required functions.
import { showBookingOverlay } from "../loggedPatient.js";
import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";

// 2. Create and return a doctor card.
export function createDoctorCard(doctor) {

    // Create the main doctor card container.
    const card = document.createElement("div");
    card.classList.add("doctor-card");

    // Retrieve the current user's role.
    const role = localStorage.getItem("userRole");

    // 3. Create doctor information section.
    const infoDiv = document.createElement("div");
    infoDiv.classList.add("doctor-info");

    // Doctor's name.
    const name = document.createElement("h3");
    name.textContent = doctor.name;

    // Doctor's specialization.
    const specialization = document.createElement("p");
    specialization.textContent = `Specialization: ${doctor.specialty}`;

    // Doctor's email.
    const email = document.createElement("p");
    email.textContent = `Email: ${doctor.email}`;

    // Doctor's availability.
    const availability = document.createElement("p");
    availability.textContent = `Availability: ${
        Array.isArray(doctor.availableTimes)
            ? doctor.availableTimes.join(", ")
            : doctor.availableTimes
    }`;

    // Append doctor information.
    infoDiv.appendChild(name);
    infoDiv.appendChild(specialization);
    infoDiv.appendChild(email);
    infoDiv.appendChild(availability);

    // 4. Create action buttons container.
    const actionsDiv = document.createElement("div");
    actionsDiv.classList.add("card-actions");

    // ==========================================
    // ADMIN ROLE ACTIONS
    // ==========================================

    if (role === "admin") {

        const removeBtn = document.createElement("button");
        removeBtn.textContent = "Delete";

        removeBtn.addEventListener("click", async () => {

            const confirmed = confirm(
                "Are you sure you want to delete this doctor?"
            );

            if (!confirmed) return;

            const token = localStorage.getItem("token");

            if (!token) {
                alert("Session expired. Please log in again.");
                window.location.href = "/";
                return;
            }

            try {
                const result = await deleteDoctor(doctor.id, token);

                if (result.success) {
                    alert(result.message || "Doctor deleted successfully.");
                    card.remove();
                } else {
                    alert(result.message || "Unable to delete doctor.");
                }

            } catch (error) {
                console.error("Error deleting doctor:", error);
                alert("An error occurred while deleting the doctor.");
            }
        });

        actionsDiv.appendChild(removeBtn);
    }

    // ==========================================
    // PATIENT (NOT LOGGED-IN) ROLE ACTIONS
    // ==========================================

    else if (role === "patient") {

        const bookNow = document.createElement("button");
        bookNow.textContent = "Book Now";

        bookNow.addEventListener("click", () => {
            alert("Patient needs to login first.");
        });

        actionsDiv.appendChild(bookNow);
    }

    // ==========================================
    // LOGGED-IN PATIENT ROLE ACTIONS
    // ==========================================

    else if (role === "loggedPatient") {

        const bookNow = document.createElement("button");
        bookNow.textContent = "Book Now";

        bookNow.addEventListener("click", async (e) => {

            const token = localStorage.getItem("token");

            if (!token) {
                alert("Session expired. Please log in again.");

                localStorage.removeItem("token");
                localStorage.setItem("userRole", "patient");

                window.location.href = "/pages/patientDashboard.html";
                return;
            }

            try {
                const patientData = await getPatientData(token);

if (!patientData || !patientData.name) {
    alert("Unable to retrieve patient information. Please log in again.");
    return;
}

showBookingOverlay(e, doctor, patientData);

            } catch (error) {
                console.error("Error fetching patient details:", error);
                alert("Unable to retrieve patient information.");
            }
        });

        actionsDiv.appendChild(bookNow);
    }

    // 5. Final assembly.
    card.appendChild(infoDiv);
    card.appendChild(actionsDiv);

    // 6. Return the completed doctor card.
    return card;
}
/*
Import the overlay function for booking appointments from loggedPatient.js

  Import the deleteDoctor API function to remove doctors (admin role) from docotrServices.js

  Import function to fetch patient details (used during booking) from patientServices.js

  Function to create and return a DOM element for a single doctor card
    Create the main container for the doctor card
    Retrieve the current user role from localStorage
    Create a div to hold doctor information
    Create and set the doctor’s name
    Create and set the doctor's specialization
    Create and set the doctor's email
    Create and list available appointment times
    Append all info elements to the doctor info container
    Create a container for card action buttons
    === ADMIN ROLE ACTIONS ===
      Create a delete button
      Add click handler for delete button
     Get the admin token from localStorage
        Call API to delete the doctor
        Show result and remove card if successful
      Add delete button to actions container
   
    === PATIENT (NOT LOGGED-IN) ROLE ACTIONS ===
      Create a book now button
      Alert patient to log in before booking
      Add button to actions container
  
    === LOGGED-IN PATIENT ROLE ACTIONS === 
      Create a book now button
      Handle booking logic for logged-in patient   
        Redirect if token not available
        Fetch patient data with token
        Show booking overlay UI with doctor and patient info
      Add button to actions container
   
  Append doctor info and action buttons to the car
  Return the complete doctor card element
*/
