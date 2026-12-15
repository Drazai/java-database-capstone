
package com.project.back_end.repo;

import com.project.back_end.models.Patient;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // 1. Find a patient using their email address.
    Patient findByEmail(String email);

    // 2. Find a patient using either their email address or phone number.
    Patient findByEmailOrPhone(String email, String phone);
}
