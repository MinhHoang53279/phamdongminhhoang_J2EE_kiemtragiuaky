package com.clinic.repository;

import com.clinic.model.PatientRole;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PatientRoleRepository extends MongoRepository<PatientRole, String> {

    List<PatientRole> findByPatientId(String patientId);

    boolean existsByPatientIdAndRoleId(String patientId, String roleId);
}
