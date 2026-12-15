package com.project.back_end.models;

// JPA imports
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;

// Validation imports
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

// JSON import
import com.fasterxml.jackson.annotation.JsonProperty;

// Java utility import
import java.util.List;

@Entity
@Table(name = "doctor")
public class Doctor {

    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 2. 'name' field:
    // - Type: private String
    // - Description:
    // - Represents the doctor's name.
    // - The @NotNull annotation ensures that the doctor's name is required.
    // - The @Size(min = 3, max = 100) annotation ensures that the name length is
    // between 3 and 100 characters.
    // - Provides validation for correct input and user experience.
    @NotNull(message = "Doctor name cannot be null")
    @Size(min = 3, max = 100, message = "Doctor name must be between 3 and 100 characters")
    @Column(nullable = false)
    private String name;

    // 3. 'specialty' field:
    // - Type: private String
    // - Description:
    // - Represents the medical specialty of the doctor.
    // - The @NotNull annotation ensures that a specialty must be provided.
    // - The @Size(min = 3, max = 50) annotation ensures that the specialty name is
    // between 3 and 50 characters long.
    @NotNull(message = "Specialty cannot be null")
    @Size(min = 3, max = 50, message = "Specialty must be between 3 and 50 characters")
    @Column(nullable = false)
    private String specialty;

    // 4. 'email' field:
    // - Type: private String
    // - Description:
    // - Represents the doctor's email address.
    // - The @NotNull annotation ensures that an email address is required.
    // - The @Email annotation validates that the email address follows a valid
    // email format (e.g., doctor@example.com).
    @NotNull(message = "Email cannot be null")
    @Email(message = "Please provide a valid email address")
    @Column(nullable = false, unique = true)
    private String email;

    // 5. 'password' field:
    // - Type: private String
    // - Description:
    // - Represents the doctor's password for login authentication.
    // - The @NotNull annotation ensures that a password must be provided.
    // - The @Size(min = 6) annotation ensures that the password must be at least 6
    // characters long.
    // - The @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) annotation
    // ensures that the password is not serialized in the response (hidden from the
    // frontend).
    @NotNull(message = "Password cannot be null")
    @Size(min = 6, message = "Password must be at least 6 characters")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    // 6. 'phone' field:
    // - Type: private String
    // - Description:
    // - Represents the doctor's phone number.
    // - The @NotNull annotation ensures that a phone number must be provided.
    // - The @Pattern(regexp = "^[0-9]{10}$") annotation validates that the phone
    // number must be exactly 10 digits
    // long.
    @NotNull(message = "Phone number cannot be null")
    @Pattern(regexp = "\\d{10}", message = "Phone number must be 10 digits")
    @Column(nullable = false)
    private String phone;

    // 7. 'availableTimes' field:
    // - Type: private List<String>
    // - Description:
    // - Represents the available times for the doctor in a list of time slots.
    // - Each time slot is represented as a string (e.g., "09:00-10:00",
    // "10:00-11:00").
    // - The @ElementCollection annotation ensures that the list of time slots is
    // stored as a separate collection in the database.
    @ElementCollection
    @CollectionTable(name = "doctor_available_times", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "available_time")
    private List<String> availableTimes;

    // 8. Getters and Setters:
    // - Standard getter and setter methods are provided for all fields: id, name,
    // specialty, email, password, phone, and availableTimes.
    public Doctor() {
    }

    // Parameterized constructor
    public Doctor(String name, String specialty, String email,
            String password, String phone,
            List<String> availableTimes) {
        this.name = name;
        this.specialty = specialty;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.availableTimes = availableTimes;
    }

    // Getter and Setter for id
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // Getter and Setter for name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter for specialty
    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    // Getter and Setter for email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter and Setter for password
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Getter and Setter for phone
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Getter and Setter for availableTimes
    public List<String> getAvailableTimes() {
        return availableTimes;
    }

    public void setAvailableTimes(List<String> availableTimes) {
        this.availableTimes = availableTimes;
    }

}
