
// patientDashboard.js

import { getDoctors, filterDoctors } from './services/doctorServices.js';
import { createDoctorCard } from './components/doctorCard.js';
import { patientSignup, patientLogin } from './services/patientServices.js';

// Run after the HTML document has been loaded
document.addEventListener("DOMContentLoaded", () => {
    loadDoctorCards();

    // Search and filter event listeners
    const searchBar = document.getElementById("searchBar");
    const filterTime = document.getElementById("filterTime");
    const filterSpecialty = document.getElementById("filterSpecialty");

    if (searchBar) {
        searchBar.addEventListener("input", filterDoctorsOnChange);
    }

    if (filterTime) {
        filterTime.addEventListener("change", filterDoctorsOnChange);
    }

    if (filterSpecialty) {
        filterSpecialty.addEventListener("change", filterDoctorsOnChange);
    }
});

// Load all doctors
async function loadDoctorCards() {
    try {
        const doctors = await getDoctors();
        renderDoctorCards(doctors);
    } catch (error) {
        console.error("Failed to load doctors:", error);
    }
}

// Render doctor cards
function renderDoctorCards(doctors) {
    const contentDiv = document.getElementById("content");

    if (!contentDiv) {
        console.error("Content element not found.");
        return;
    }

    contentDiv.innerHTML = "";

    if (!doctors || doctors.length === 0) {
        contentDiv.innerHTML = "<p>No doctors found.</p>";
        return;
    }

    doctors.forEach(doctor => {
        const card = createDoctorCard(doctor);
        contentDiv.appendChild(card);
    });
}

// Filter doctors based on search and filter selections
async function filterDoctorsOnChange() {
    const searchValue = document.getElementById("searchBar")?.value.trim() || "";
    const timeValue = document.getElementById("filterTime")?.value || "";
    const specialtyValue = document.getElementById("filterSpecialty")?.value || "";

    const name = searchValue.length > 0 ? searchValue : null;
    const time = timeValue.length > 0 ? timeValue : null;
    const specialty = specialtyValue.length > 0 ? specialtyValue : null;

    try {
        const response = await filterDoctors(name, time, specialty);
        const doctors = response?.doctors || [];

        renderDoctorCards(doctors);

        if (doctors.length === 0) {
            document.getElementById("content").innerHTML =
                "<p>No doctors found with the given filters.</p>";
        }
    } catch (error) {
        console.error("Failed to filter doctors:", error);
        alert("An error occurred while filtering doctors.");
    }
}

// Patient signup
window.signupPatient = async function () {
    try {
        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const phone = document.getElementById("phone").value.trim();
        const address = document.getElementById("address").value.trim();

        const data = { name, email, password, phone, address };

        const { success, message } = await patientSignup(data);

        if (success) {
            alert(message);
            document.getElementById("modal").style.display = "none";
            window.location.reload();
        } else {
            alert(message);
        }

    } catch (error) {
        console.error("Signup failed:", error);
        alert("An error occurred while signing up.");
    }
};

// Patient login
window.loginPatient = async function () {
    try {
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        const data = { email, password };

        const response = await patientLogin(data);

        if (response.ok) {
            const result = await response.json();

            if (!result.token) {
                throw new Error("Login response did not contain a token.");
            }

            // Save the authentication token before changing the role
            localStorage.setItem("token", result.token);

            // Set the role and navigate to the logged-in patient dashboard
            window.selectRole("loggedPatient");

        } else {
            alert("Invalid credentials!");
        }

    } catch (error) {
        console.error("Login failed:", error);
        alert("Failed to login. Please try again.");
    }
};
