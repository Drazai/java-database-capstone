# Smart Clinic Management System – User Stories

This document defines the functional requirements of the Smart Clinic Management System from the perspectives of three user roles: Admin, Patient, and Doctor.

Each user story describes a feature, its expected outcome, acceptance criteria, priority, and estimated development effort.

---

# 1. Admin User Stories

## US-ADM-01: Admin Login

**Title:** Secure Admin Login

_As an admin, I want to log into the portal with my username and password, so that I can securely manage the platform._

**Acceptance Criteria:**
1. The admin can enter a username and password.
2. The system validates the login credentials before granting access.
3. Invalid credentials are rejected and an appropriate error message is displayed.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Only authorized admin accounts should have access to the admin dashboard.
- Passwords must be handled securely.

## US-ADM-02: Admin Logout

**Title:** Admin Logout

_As an admin, I want to log out of the portal, so that I can protect system access after completing my tasks._

**Acceptance Criteria:**
1. The admin can log out using the logout option.
2. The system ends the admin's authenticated session.
3. The admin is redirected to the login page after logging out.

**Priority:** High  
**Story Points:** 2

**Notes:**
- Restricted pages should not remain accessible through the previous authenticated session.

## US-ADM-03: Add Doctors

**Title:** Add Doctor Profile

_As an admin, I want to add doctors to the portal, so that they can be included in the clinic's system._

**Acceptance Criteria:**
1. The admin can enter the required doctor information.
2. The system validates the submitted information.
3. The doctor profile is saved and becomes available in the portal.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Doctor information should be stored in the MySQL database.
- Required fields should not be left empty.

## US-ADM-04: Delete Doctor Profile

**Title:** Delete Doctor Profile

_As an admin, I want to delete a doctor's profile from the portal, so that outdated or unnecessary doctor accounts can be removed._

**Acceptance Criteria:**
1. The admin can select an existing doctor profile.
2. The system requests confirmation before deleting the profile.
3. The selected profile is removed from the active doctor records.

**Priority:** Medium  
**Story Points:** 3

**Notes:**
- Consider existing appointments associated with the doctor before deletion.
- Only authorized admins can perform this operation.

## US-ADM-05: Generate Monthly Appointment Statistics

**Title:** Retrieve Monthly Appointment Statistics

_As an admin, I want to run a MySQL stored procedure through the MySQL CLI to retrieve the number of appointments per month, so that I can monitor clinic usage statistics._

**Acceptance Criteria:**
1. A MySQL stored procedure is available to calculate appointment counts by month.
2. The procedure groups appointment records according to their month.
3. The procedure returns the total number of appointments for each month.

**Priority:** Medium  
**Story Points:** 5

**Notes:**
- The stored procedure should use appointment data from the MySQL database.
- The procedure should be executable through the MySQL command-line interface.

---

# 2. Patient User Stories

## US-PAT-01: View Doctors Without Logging In

**Title:** Browse Available Doctors

_As a patient, I want to view a list of doctors without logging in, so that I can explore available doctors before registering._

**Acceptance Criteria:**
1. The doctor list is accessible without patient authentication.
2. The system displays available doctor profiles.
3. Patients can view relevant doctor information before creating an account.

**Priority:** High  
**Story Points:** 2

**Notes:**
- Only publicly available doctor information should be displayed.

## US-PAT-02: Patient Registration

**Title:** Patient Sign Up

_As a patient, I want to sign up using my email and password, so that I can create an account and book appointments._

**Acceptance Criteria:**
1. The patient can submit an email address and password.
2. The system validates the registration information.
3. A patient account is created when the submitted information is valid.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Email addresses should be unique.
- Passwords should be securely stored.

## US-PAT-03: Patient Login

**Title:** Patient Login

_As a patient, I want to log into the portal, so that I can access and manage my bookings._

**Acceptance Criteria:**
1. The patient can enter their registered email and password.
2. The system verifies the submitted credentials.
3. Successfully authenticated patients can access their dashboard.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Only registered patients should be able to log in.

## US-PAT-04: Patient Logout

**Title:** Patient Logout

_As a patient, I want to log out of the portal, so that I can secure my account after using the system._

**Acceptance Criteria:**
1. The patient can select the logout option.
2. The system terminates the patient's authenticated session.
3. The patient is redirected to the login page or public page.

**Priority:** High  
**Story Points:** 2

**Notes:**
- Authenticated pages should require login again after logout.

## US-PAT-05: Book an Hour-Long Appointment

**Title:** Book Doctor Appointment

_As a patient, I want to log into the portal and book an hour-long appointment with a doctor, so that I can schedule a consultation._

**Acceptance Criteria:**
1. The patient must be authenticated before booking.
2. The patient can select a doctor and an available appointment slot.
3. The appointment is scheduled for one hour and saved successfully.

**Priority:** High  
**Story Points:** 5

**Notes:**
- Appointment slots should be checked for availability.
- The system should prevent conflicting bookings.

## US-PAT-06: View Upcoming Appointments

**Title:** View Upcoming Appointments

_As a patient, I want to view my upcoming appointments, so that I can prepare for my scheduled consultations._

**Acceptance Criteria:**
1. The patient can access their upcoming appointment list.
2. The system displays appointment dates, times, and doctor information.
3. Only appointments belonging to the authenticated patient are displayed.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Past appointments should not appear in the upcoming appointment list.

---

# 3. Doctor User Stories

## US-DOC-01: Doctor Login

**Title:** Doctor Login

_As a doctor, I want to log into the portal, so that I can manage my appointments._

**Acceptance Criteria:**
1. The doctor can enter their login credentials.
2. The system validates the doctor's credentials.
3. Successfully authenticated doctors can access their dashboard.

**Priority:** High  
**Story Points:** 3

**Notes:**
- Only authorized doctor accounts should have access to the doctor dashboard.

## US-DOC-02: Doctor Logout

**Title:** Doctor Logout

_As a doctor, I want to log out of the portal, so that I can protect my account and patient-related data._

**Acceptance Criteria:**
1. The doctor can select the logout option.
2. The system terminates the doctor's authenticated session.
3. The doctor is redirected to the login page.

**Priority:** High  
**Story Points:** 2

**Notes:**
- Restricted doctor pages should require authentication.

## US-DOC-03: View Appointment Calendar

**Title:** View Doctor Appointment Calendar

_As a doctor, I want to view my appointment calendar, so that I can stay organized and keep track of scheduled consultations._

**Acceptance Criteria:**
1. The doctor can access their appointment calendar.
2. The system displays scheduled appointments with their dates and times.
3. The doctor can identify upcoming appointments from the calendar.

**Priority:** High  
**Story Points:** 3

**Notes:**
- The calendar should display appointments associated with the authenticated doctor.

## US-DOC-04: Mark Doctor Unavailability

**Title:** Manage Doctor Availability

_As a doctor, I want to mark periods when I am unavailable, so that patients can only book appointments during my available time slots._

**Acceptance Criteria:**
1. The doctor can specify unavailable dates or time periods.
2. The system records the doctor's availability changes.
3. Unavailable time slots are excluded from patient booking options.

**Priority:** High  
**Story Points:** 5

**Notes:**
- Existing appointments should be considered when changing availability.
- The system should prevent bookings during unavailable periods.

## US-DOC-05: Update Doctor Profile

**Title:** Update Doctor Profile Information

_As a doctor, I want to update my profile with my specialization and contact information, so that patients can access accurate and up-to-date information._

**Acceptance Criteria:**
1. The doctor can view and edit their profile information.
2. The system validates the updated information.
3. The updated specialization and contact information are saved successfully.

**Priority:** Medium  
**Story Points:** 3

**Notes:**
- Only the authenticated doctor should be able to update their own profile.

## US-DOC-06: View Upcoming Patient Details

**Title:** View Patient Appointment Details

_As a doctor, I want to view patient details for my upcoming appointments, so that I can prepare for scheduled consultations._

**Acceptance Criteria:**
1. The doctor can access patient information associated with upcoming appointments.
2. The system displays relevant patient details.
3. The doctor can only access patient records associated with their authorized appointments.

**Priority:** High  
**Story Points:** 5

**Notes:**
- Patient information must be protected and accessible only to authorized doctors.
- Only relevant information required for consultation should be displayed.

---

# End of User Stories