# Smart Clinic Management System — Schema Design

## MySQL Database Design

MySQL is used to store the clinic's structured operational data, including patient accounts, doctor profiles, appointment records, and administrator accounts.

The database consists of four main tables: `patients`, `doctors`, `appointments`, and `admins`.

### Table: patients

Stores information about patients who register and use the clinic management system.

| Column Name | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| full_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| date_of_birth | DATE | NULL |
| gender | VARCHAR(20) | NULL |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**Design Notes:**
- Each patient is assigned a unique ID.
- Email addresses must be unique to prevent duplicate patient accounts.
- Passwords are stored as secure password hashes rather than plain text.
- Phone number, date of birth, and gender are optional because they may not be required during initial registration.

### Table: doctors

Stores doctor profiles and professional information displayed to patients.

| Column Name | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| full_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| specialization | VARCHAR(100) | NOT NULL |
| consultation_fee | DECIMAL(10,2) | NOT NULL, DEFAULT 0.00 |
| is_active | BOOLEAN | NOT NULL, DEFAULT TRUE |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**Design Notes:**
- Each doctor has a unique ID and email address.
- Specialization identifies the doctor's medical field.
- Consultation fees use DECIMAL to store monetary values accurately.
- The `is_active` field indicates whether a doctor is currently available for patients to select.
- Doctor records should generally be deactivated rather than permanently deleted when they have existing appointment records.

### Table: appointments

Stores appointment bookings between patients and doctors.

| Column Name | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| patient_id | BIGINT | NOT NULL, Foreign Key → patients(id) |
| doctor_id | BIGINT | NOT NULL, Foreign Key → doctors(id) |
| appointment_time | DATETIME | NOT NULL |
| duration_minutes | SMALLINT | NOT NULL, DEFAULT 60 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'SCHEDULED' |
| reason | TEXT | NULL |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**Design Notes:**
- `patient_id` references the patient who booked the appointment.
- `doctor_id` references the doctor assigned to the appointment.
- Each appointment is linked to one patient and one doctor.
- The default appointment duration is 60 minutes.
- The status field can contain values such as SCHEDULED, COMPLETED, and CANCELLED.
- A doctor should not have overlapping active appointments. The application must check appointment time ranges before confirming a booking.
- Foreign keys use ON DELETE RESTRICT to prevent deleting patients or doctors who have appointment records. This helps preserve appointment history.

### Table: admins

Stores administrator account information used to manage the clinic management system.

| Column Name | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Auto Increment |
| username | VARCHAR(50) | NOT NULL, UNIQUE |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| password_hash | VARCHAR(255) | NOT NULL |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

**Design Notes:**
- Each administrator has a unique username and email address.
- Passwords are stored as secure hashes.
- Administrator accounts are separated from patient and doctor accounts to support different access permissions.

### Relationships Between Tables

The MySQL database uses foreign keys to establish relationships between the tables.

1. One patient can have multiple appointments.
2. One doctor can have multiple appointments.
3. Each appointment belongs to one patient and one doctor.
4. Administrator accounts are maintained separately and are responsible for managing the system.

**Additional Design Considerations:**

- Patient and doctor records should not be automatically deleted when an appointment exists, because historical appointment information must be retained.
- Email uniqueness is enforced through database constraints.
- Email and phone number formats should also be validated by the application.
- Appointment availability should be checked by the application before a booking is confirmed, including checks for overlapping time periods.

---

## MongoDB Collection Design

MongoDB is used to store prescription information in a flexible document structure.

The `prescriptions` collection stores prescription details associated with patient appointments. Unlike relational tables, MongoDB documents can contain nested objects and arrays, making it suitable for prescriptions that may include multiple medications and different instructions.

### Collection: prescriptions

**Example MongoDB Document:**

```json
{
  "_id": "prescription_001",
  "patientId": 1,
  "doctorId": 5,
  "appointmentId": 51,
  "medications": [
    {
      "name": "Paracetamol",
      "dosage": "500mg",
      "frequency": "Every 6 hours",
      "duration": "5 days"
    },
    {
      "name": "Cetirizine",
      "dosage": "10mg",
      "frequency": "Once daily",
      "duration": "3 days"
    }
  ],
  "doctorNotes": "Take medication after meals.",
  "pharmacy": {
    "name": "Clinic Pharmacy",
    "location": "Main Branch"
  },
  "createdAt": "2026-11-29T10:30:00Z",
  "status": "ACTIVE"
}
```

**Design Notes:**

- The `_id` field uniquely identifies each prescription document.
- `patientId`, `doctorId`, and `appointmentId` reference the corresponding records in MySQL instead of duplicating complete patient and doctor information.
- The `medications` array allows one prescription to contain multiple medications, each with its own dosage, frequency, and duration.
- The `pharmacy` field is a nested document containing pharmacy information.
- `doctorNotes` stores additional instructions or information provided by the doctor.
- `createdAt` records when the prescription was created.
- The flexible document structure allows additional prescription fields to be introduced without requiring changes to a fixed relational table structure.

### Design Justification

MySQL and MongoDB serve different purposes in the Smart Clinic Management System.

MySQL manages structured information that requires relationships and data integrity, such as patient accounts, doctor profiles, and appointments. Primary keys and foreign keys help maintain consistency between related records.

MongoDB manages prescription documents that may contain varying numbers of medications, nested pharmacy information, and additional medical instructions. Its flexible document structure makes it easier to accommodate changes in prescription requirements.

Using both databases allows the application to manage structured clinic operations while supporting flexible prescription information.
