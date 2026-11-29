# Application Architecture

## Section 1: Architecture Summary

The Smart Clinic Management System is built using Spring Boot and follows a layered architecture that combines the Model-View-Controller (MVC) pattern with REST API functionality.

The Admin and Doctor dashboards use Thymeleaf templates, which are handled by Thymeleaf controllers. Other modules, including Appointments, Patient Dashboard, and Patient Record, communicate with the application through REST controllers using JSON APIs.

Both types of controllers interact with a common service layer, which handles the application's business logic and communicates with the appropriate repositories. The repositories are responsible for accessing the application's databases.

The application uses two databases: MySQL and MongoDB. MySQL stores information about Patients, Doctors, Appointments, and Admins using JPA entities, while MongoDB stores prescription information using document models. This architecture separates the application's user interface, business logic, and data-access responsibilities.

## Section 2: Numbered Flow of Data and Control

1. Users interact with the application through the Admin Dashboard, Doctor Dashboard, and REST-based modules such as Appointments, Patient Dashboard, and Patient Record.

2. Requests from the Admin and Doctor dashboards are handled by Thymeleaf controllers, while requests from the REST modules are handled by REST controllers.

3. Both types of controllers call the common service layer, which processes business logic and determines the appropriate operations.

4. The service layer communicates with MySQL repositories or the MongoDB repository to perform the required data-access operations.

5. The repositories access their respective databases. MySQL stores patient, doctor, appointment, and admin information, while MongoDB stores prescription information.

6. MySQL data is represented using JPA entities, which map the Patient, Doctor, Appointment, and Admin models to relational database records. MongoDB uses document models to represent prescription data.

7. The MySQL models consist of Patient, Doctor, Appointment, and Admin entities, while the MongoDB models contain the Prescription document. These models define how application data is structured and stored.