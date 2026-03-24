package com.clinic.service;

import com.clinic.dto.AppointmentView;
import com.clinic.model.Appointment;
import com.clinic.model.Department;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DepartmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DepartmentRepository departmentRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    public void createAppointment(String doctorId, String username, LocalDate appointmentDate) {
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Vui long chon ngay kham.");
        }
        if (appointmentDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngay kham khong duoc nho hon ngay hien tai.");
        }

        Patient patient = patientRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay benh nhan dang dang nhap."));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay bac si."));

        boolean duplicated = appointmentRepository.existsByPatientIdAndDoctorIdAndAppointmentDate(
                patient.getId(),
                doctor.getId(),
                appointmentDate
        );

        if (duplicated) {
            throw new IllegalArgumentException("Ban da dat lich cung bac si nay vao ngay da chon.");
        }

        Appointment appointment = new Appointment(patient.getId(), doctor.getId(), appointmentDate);
        appointmentRepository.save(appointment);
    }

    public List<AppointmentView> getAppointmentsForPatient(String username) {
        Patient patient = patientRepository.findByUsername(username)
                .orElse(null);
        if (patient == null) {
            return Collections.emptyList();
        }

        List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByAppointmentDateDesc(patient.getId());
        if (appointments.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> doctorIds = appointments.stream()
                .map(Appointment::getDoctorId)
                .collect(Collectors.toSet());
        Map<String, Doctor> doctorsById = doctorRepository.findAllById(doctorIds)
                .stream()
                .collect(Collectors.toMap(Doctor::getId, doctor -> doctor));

        Set<String> departmentIds = doctorsById.values().stream()
                .map(Doctor::getDepartmentId)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());
        Map<String, String> departmentNamesById = departmentRepository.findAllById(departmentIds)
                .stream()
                .collect(Collectors.toMap(Department::getId, Department::getName));

        return appointments.stream()
                .map(appointment -> {
                    Doctor doctor = doctorsById.get(appointment.getDoctorId());
                    if (doctor == null) {
                        return new AppointmentView(
                                "Bac si da bi xoa",
                                "Chua cap nhat",
                                appointment.getAppointmentDate(),
                                "/images/doctor-1.svg"
                        );
                    }

                    String departmentName = departmentNamesById.getOrDefault(doctor.getDepartmentId(), "Chua cap nhat");
                    return new AppointmentView(
                            doctor.getName(),
                            departmentName,
                            appointment.getAppointmentDate(),
                            doctor.getImage()
                    );
                })
                .toList();
    }
}
