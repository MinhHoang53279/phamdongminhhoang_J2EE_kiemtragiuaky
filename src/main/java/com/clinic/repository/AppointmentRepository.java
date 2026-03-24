package com.clinic.repository;

import com.clinic.model.Appointment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends MongoRepository<Appointment, String> {

    List<Appointment> findByPatientIdOrderByAppointmentDateDesc(String patientId);

    boolean existsByPatientIdAndDoctorIdAndAppointmentDate(String patientId, String doctorId, LocalDate appointmentDate);
}
