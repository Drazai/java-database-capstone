

/*
 * header.js
 * Dynamically renders the website header based on the user's role
 * and login status.
 */

// 1. Render the header
function renderHeader() {
    const headerDiv = document.getElementById("header");

    // Stop if this page does not contain a header element.
    if (!headerDiv) {
        return;
    }

    // 2. Check whether the current page is the homepage.
    const currentPath = window.location.pathname;

    if (currentPath === "/" || currentPath === "/index.html") {
        // Clear previous session information on the homepage.
        localStorage.removeItem("userRole");
        localStorage.removeItem("token");

        headerDiv.innerHTML = `
            <header class="header">
                <div class="logo-section">
                    <a href="/" class="logo-link">
                        <img
                            src="/assets/images/logo/logo.png"
                            alt="Hospital CMS Logo"
                            class="logo-img"
                        >
                        <span class="logo-title">Hospital CMS</span>
                    </a>
                </div>
            </header>
        `;

        return;
    }

    // 3. Retrieve the user's role and authentication token.
    const role = localStorage.getItem("userRole");
    const token = localStorage.getItem("token");

    // 4. Check whether the user's session is valid.
    if (
        (role === "loggedPatient" || role === "admin" || role === "doctor")
        && !token
    ) {
        localStorage.removeItem("userRole");
        localStorage.removeItem("token");

        alert("Session expired or invalid login. Please log in again.");

        window.location.href = "/";
        return;
    }

    // 5. Initialize the header with the logo and navigation section.
    let headerContent = `
        <header class="header">
            <div class="logo-section">
                <a href="/" class="logo-link">
                    <img
                        src="/assets/images/logo/logo.png"
                        alt="Hospital CMS Logo"
                        class="logo-img"
                    >
                    <span class="logo-title">Hospital CMS</span>
                </a>
            </div>

            <nav>
    `;

    // 6. Add navigation options according to the user's role.

    if (role === "admin") {
        headerContent += `
            <button type="button" id="addDocBtn" class="adminBtn">
                Add Doctor
            </button>

            <button type="button" id="logoutBtn" class="adminBtn">
                Logout
            </button>
        `;

    } else if (role === "doctor") {
        headerContent += `
            <button type="button" id="doctorHomeBtn" class="adminBtn">
                Home
            </button>

            <button type="button" id="logoutBtn" class="adminBtn">
                Logout
            </button>
        `;

    } else if (role === "patient") {
        headerContent += `
            <button type="button" id="patientLogin" class="adminBtn">
                Login
            </button>

            <button type="button" id="patientSignup" class="adminBtn">
                Sign Up
            </button>
        `;

    } else if (role === "loggedPatient") {
        headerContent += `
            <button type="button" id="home" class="adminBtn">
                Home
            </button>

            <button type="button" id="patientAppointments" class="adminBtn">
                Appointments
            </button>

            <button type="button" id="logoutPatientBtn" class="adminBtn">
                Logout
            </button>
        `;
    }

    // 7. Close the navigation and header elements.
    headerContent += `
            </nav>
        </header>
    `;

    // 8. Insert the generated header into the page.
    headerDiv.innerHTML = headerContent;

    // 9. Attach event listeners to the generated buttons.
    attachHeaderButtonListeners();
}


// 10. Attach event listeners to header buttons.
function attachHeaderButtonListeners() {

    // Add Doctor button (Admin).
    const addDoctorBtn = document.getElementById("addDocBtn");

    if (addDoctorBtn) {
        addDoctorBtn.addEventListener("click", () => {
            import("./modals.js")
                .then(({ openModal }) => {
                    openModal("addDoctor");
                })
                .catch(error => {
                    console.error("Unable to open Add Doctor modal:", error);
                });
        });
    }

    // Patient Login button.
    const patientLoginBtn = document.getElementById("patientLogin");

    if (patientLoginBtn) {
        patientLoginBtn.addEventListener("click", () => {
            import("./modals.js")
                .then(({ openModal }) => {
                    openModal("patientLogin");
                })
                .catch(error => {
                    console.error("Unable to open Patient Login modal:", error);
                });
        });
    }

    // Patient Sign Up button.
    const patientSignupBtn = document.getElementById("patientSignup");

    if (patientSignupBtn) {
        patientSignupBtn.addEventListener("click", () => {
            import("./modals.js")
                .then(({ openModal }) => {
                    openModal("patientSignup");
                })
                .catch(error => {
                    console.error("Unable to open Patient Signup modal:", error);
                });
        });
    }

    // Doctor Home button.
    const doctorHomeBtn = document.getElementById("doctorHomeBtn");

    if (doctorHomeBtn) {
        doctorHomeBtn.addEventListener("click", () => {
            if (typeof selectRole === "function") {
                selectRole("doctor");
            } else {
                console.error("selectRole() is not available.");
            }
        });
    }

    // Logged-in Patient Home button.
    const homeBtn = document.getElementById("home");

    if (homeBtn) {
        homeBtn.addEventListener("click", () => {
            window.location.href = "/pages/loggedPatientDashboard.html";
        });
    }

    // Patient Appointments button.
    const appointmentsBtn = document.getElementById("patientAppointments");

    if (appointmentsBtn) {
        appointmentsBtn.addEventListener("click", () => {
            window.location.href = "/pages/patientAppointments.html";
        });
    }

    // Logout button (Admin or Doctor).
    const logoutBtn = document.getElementById("logoutBtn");

    if (logoutBtn) {
        logoutBtn.addEventListener("click", logout);
    }

    // Logout button (Logged-in Patient).
    const logoutPatientBtn = document.getElementById("logoutPatientBtn");

    if (logoutPatientBtn) {
        logoutPatientBtn.addEventListener("click", logoutPatient);
    }
}


// 11. Logout function for Admin and Doctor.
function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("userRole");

    window.location.href = "/";
}


// 12. Logout function for Logged-in Patient.
function logoutPatient() {
    localStorage.removeItem("token");

    // Change the role back to a regular patient.
    localStorage.setItem("userRole", "patient");

    window.location.href = "/pages/patientDashboard.html";
}


// 13. Render the header when this script loads.
renderHeader();
/*
  Step-by-Step Explanation of Header Section Rendering

  This code dynamically renders the header section of the page based on the user's role, session status, and available actions (such as login, logout, or role-switching).

  1. Define the `renderHeader` Function

     * The `renderHeader` function is responsible for rendering the entire header based on the user's session, role, and whether they are logged in.

  2. Select the Header Div

     * The `headerDiv` variable retrieves the HTML element with the ID `header`, where the header content will be inserted.
       ```javascript
       const headerDiv = document.getElementById("header");
       ```

  3. Check if the Current Page is the Root Page

     * The `window.location.pathname` is checked to see if the current page is the root (`/`). If true, the user's session data (role) is removed from `localStorage`, and the header is rendered without any user-specific elements (just the logo and site title).
       ```javascript
       if (window.location.pathname.endsWith("/")) {
         localStorage.removeItem("userRole");
         headerDiv.innerHTML = `
           <header class="header">
             <div class="logo-section">
               <img src="../assets/images/logo/logo.png" alt="Hospital CRM Logo" class="logo-img">
               <span class="logo-title">Hospital CMS</span>
             </div>
           </header>`;
         return;
       }
       ```

  4. Retrieve the User's Role and Token from LocalStorage

     * The `role` (user role like admin, patient, doctor) and `token` (authentication token) are retrieved from `localStorage` to determine the user's current session.
       ```javascript
       const role = localStorage.getItem("userRole");
       const token = localStorage.getItem("token");
       ```

  5. Initialize Header Content

     * The `headerContent` variable is initialized with basic header HTML (logo section), to which additional elements will be added based on the user's role.
       ```javascript
       let headerContent = `<header class="header">
         <div class="logo-section">
           <img src="../assets/images/logo/logo.png" alt="Hospital CRM Logo" class="logo-img">
           <span class="logo-title">Hospital CMS</span>
         </div>
         <nav>`;
       ```

  6. Handle Session Expiry or Invalid Login

     * If a user with a role like `loggedPatient`, `admin`, or `doctor` does not have a valid `token`, the session is considered expired or invalid. The user is logged out, and a message is shown.
       ```javascript
       if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
         localStorage.removeItem("userRole");
         alert("Session expired or invalid login. Please log in again.");
         window.location.href = "/";   or a specific login page
         return;
       }
       ```

  7. Add Role-Specific Header Content

     * Depending on the user's role, different actions or buttons are rendered in the header:
       - **Admin**: Can add a doctor and log out.
       - **Doctor**: Has a home button and log out.
       - **Patient**: Shows login and signup buttons.
       - **LoggedPatient**: Has home, appointments, and logout options.
       ```javascript
       else if (role === "admin") {
         headerContent += `
           <button id="addDocBtn" class="adminBtn" onclick="openModal('addDoctor')">Add Doctor</button>
           <a href="#" onclick="logout()">Logout</a>`;
       } else if (role === "doctor") {
         headerContent += `
           <button class="adminBtn"  onclick="selectRole('doctor')">Home</button>
           <a href="#" onclick="logout()">Logout</a>`;
       } else if (role === "patient") {
         headerContent += `
           <button id="patientLogin" class="adminBtn">Login</button>
           <button id="patientSignup" class="adminBtn">Sign Up</button>`;
       } else if (role === "loggedPatient") {
         headerContent += `
           <button id="home" class="adminBtn" onclick="window.location.href='/pages/loggedPatientDashboard.html'">Home</button>
           <button id="patientAppointments" class="adminBtn" onclick="window.location.href='/pages/patientAppointments.html'">Appointments</button>
           <a href="#" onclick="logoutPatient()">Logout</a>`;
       }
       ```



  9. Close the Header Section



  10. Render the Header Content

     * Insert the dynamically generated `headerContent` into the `headerDiv` element.
       ```javascript
       headerDiv.innerHTML = headerContent;
       ```

  11. Attach Event Listeners to Header Buttons

     * Call `attachHeaderButtonListeners` to add event listeners to any dynamically created buttons in the header (e.g., login, logout, home).
       ```javascript
       attachHeaderButtonListeners();
       ```


  ### Helper Functions

  13. **attachHeaderButtonListeners**: Adds event listeners to login buttons for "Doctor" and "Admin" roles. If clicked, it opens the respective login modal.

  14. **logout**: Removes user session data and redirects the user to the root page.

  15. **logoutPatient**: Removes the patient's session token and redirects to the patient dashboard.

  16. **Render the Header**: Finally, the `renderHeader()` function is called to initialize the header rendering process when the page loads.
*/
   
