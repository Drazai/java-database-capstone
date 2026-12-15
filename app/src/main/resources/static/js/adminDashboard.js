
import {
    getDoctors,
    filterDoctors,
    saveDoctor
} from "./services/doctorServices.js";

import { createDoctorCard } from "./components/doctorCard.js";


// Load all doctors when the page is ready.
document.addEventListener("DOMContentLoaded", () => {
    loadDoctorCards();

    const searchBar = document.getElementById("searchBar");
    const sortByTime = document.getElementById("sortByTime");
    const specialtyFilter = document.getElementById("specialtyFilter");

    if (searchBar) {
        searchBar.addEventListener("input", filterDoctorsOnChange);
    }

    if (sortByTime) {
        sortByTime.addEventListener("change", filterDoctorsOnChange);
    }

    if (specialtyFilter) {
        specialtyFilter.addEventListener("change", filterDoctorsOnChange);
    }
});


// Fetch and display all doctors.
async function loadDoctorCards() {
    try {
        const doctors = await getDoctors();

        renderDoctorCards(doctors);

    } catch (error) {
        console.error("Error loading doctors:", error);
    }
}


// Filter doctors based on search and dropdown values.
async function filterDoctorsOnChange() {
    const nameValue = document.getElementById("searchBar").value.trim();
    const timeValue = document.getElementById("sortByTime").value;
    const specialtyValue = document.getElementById("specialtyFilter").value;

    const name = nameValue === "" ? null : nameValue;
    const time = timeValue === "" ? null : timeValue;
    const specialty = specialtyValue === "" ? null : specialtyValue;

    try {
        const result = await filterDoctors(name, time, specialty);

        // Support either an array or an object containing doctors.
        const doctors = Array.isArray(result)
            ? result
            : result?.doctors || [];

        if (doctors.length > 0) {
            renderDoctorCards(doctors);
        } else {
            const content = document.getElementById("content");
            content.innerHTML = "<p>No doctors found with the given filters.</p>";
        }

    } catch (error) {
        console.error("Error filtering doctors:", error);
        alert("Unable to filter doctors. Please try again.");
    }
}


// Render a list of doctor cards.
function renderDoctorCards(doctors) {
    const content = document.getElementById("content");

    content.innerHTML = "";

    doctors.forEach(doctor => {
        const doctorCard = createDoctorCard(doctor);
        content.appendChild(doctorCard);
    });
}


// Add a new doctor.
async function adminAddDoctor() {
    const name = document.getElementById("doctorName").value.trim();
    const specialization = document.getElementById("specialization").value;
    const email = document.getElementById("doctorEmail").value.trim();
    const password = document.getElementById("doctorPassword").value;
    const phone = document.getElementById("doctorPhone").value.trim();

    const availability = Array.from(
        document.querySelectorAll('input[name="availability"]:checked')
    ).map(checkbox => checkbox.value);

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Session expired. Please log in again.");
        window.location.href = "/";
        return;
    }

    if (!name || !specialization || !email || !password || !phone || availability.length === 0) {
        alert("Please complete all fields and select at least one availability time.");
        return;
    }

   const doctor = {
    name,
    specialty: specialization,
    email,
    password,
    phone,
    availableTimes: availability
};

    try {
        const result = await saveDoctor(doctor, token);

        if (result.success) {
            alert(result.message || "Doctor added successfully.");

            document.getElementById("modal").style.display = "none";

            await loadDoctorCards();

        } else {
            alert(result.message || "Failed to add doctor.");
        }

    } catch (error) {
        console.error("Error adding doctor:", error);
        alert("An error occurred while adding the doctor.");
    }
}


// Make the function accessible to modals.js.
window.adminAddDoctor = adminAddDoctor;

/*
  This script handles the admin dashboard functionality for managing doctors:
  - Loads all doctor cards
  - Filters doctors by name, time, or specialty
  - Adds a new doctor via modal form


  Attach a click listener to the "Add Doctor" button
  When clicked, it opens a modal form using openModal('addDoctor')


  When the DOM is fully loaded:
    - Call loadDoctorCards() to fetch and display all doctors


  Function: loadDoctorCards
  Purpose: Fetch all doctors and display them as cards

    Call getDoctors() from the service layer
    Clear the current content area
    For each doctor returned:
    - Create a doctor card using createDoctorCard()
    - Append it to the content div

    Handle any fetch errors by logging them


  Attach 'input' and 'change' event listeners to the search bar and filter dropdowns
  On any input change, call filterDoctorsOnChange()


  Function: filterDoctorsOnChange
  Purpose: Filter doctors based on name, available time, and specialty

    Read values from the search bar and filters
    Normalize empty values to null
    Call filterDoctors(name, time, specialty) from the service

    If doctors are found:
    - Render them using createDoctorCard()
    If no doctors match the filter:
    - Show a message: "No doctors found with the given filters."

    Catch and display any errors with an alert


  Function: renderDoctorCards
  Purpose: A helper function to render a list of doctors passed to it

    Clear the content area
    Loop through the doctors and append each card to the content area


  Function: adminAddDoctor
  Purpose: Collect form data and add a new doctor to the system

    Collect input values from the modal form
    - Includes name, email, phone, password, specialty, and available times

    Retrieve the authentication token from localStorage
    - If no token is found, show an alert and stop execution

    Build a doctor object with the form values

    Call saveDoctor(doctor, token) from the service

    If save is successful:
    - Show a success message
    - Close the modal and reload the page

    If saving fails, show an error message
*/
