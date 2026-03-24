package com.clinic.repository;

import com.clinic.model.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DoctorRepository extends MongoRepository<Doctor, String> {

    Page<Doctor> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
