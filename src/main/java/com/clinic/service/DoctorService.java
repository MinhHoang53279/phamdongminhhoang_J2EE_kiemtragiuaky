package com.clinic.service;

import com.clinic.dto.DoctorCard;
import com.clinic.dto.DoctorForm;
import com.clinic.model.Department;
import com.clinic.model.Doctor;
import com.clinic.repository.DepartmentRepository;
import com.clinic.repository.DoctorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorService(DoctorRepository doctorRepository, DepartmentRepository departmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    public Page<DoctorCard> getDoctorsForHome(int page, int size) {
        return getDoctorsForHome(page, size, "");
    }

    public Page<DoctorCard> getDoctorsForHome(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Doctor> doctorPage;
        if (keyword == null || keyword.isBlank()) {
            doctorPage = doctorRepository.findAll(pageable);
        } else {
            doctorPage = doctorRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }

        Map<String, String> departmentsById = getDepartmentMapByIds(doctorPage.getContent().stream()
                .map(Doctor::getDepartmentId)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet()));

        return doctorPage.map(doctor -> toDoctorCard(doctor, departmentsById));
    }

    public List<DoctorCard> getDoctorsForAdmin() {
        List<Doctor> doctors = doctorRepository.findAll(Sort.by("name").ascending());
        if (doctors.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, String> departmentsById = getDepartmentMapByIds(doctors.stream()
                .map(Doctor::getDepartmentId)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet()));

        return doctors.stream()
                .map(doctor -> toDoctorCard(doctor, departmentsById))
                .toList();
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll(Sort.by("name").ascending());
    }

    public Optional<Doctor> findDoctorById(String id) {
        return doctorRepository.findById(id);
    }

    public Optional<DoctorCard> findDoctorCardById(String id) {
        return doctorRepository.findById(id)
                .map(doctor -> {
                    Set<String> departmentIds = Collections.emptySet();
                    if (doctor.getDepartmentId() != null && !doctor.getDepartmentId().isBlank()) {
                        departmentIds = Set.of(doctor.getDepartmentId());
                    }
                    Map<String, String> departmentsById = getDepartmentMapByIds(departmentIds);
                    return toDoctorCard(doctor, departmentsById);
                });
    }

    public boolean departmentExists(String departmentId) {
        if (departmentId == null || departmentId.isBlank()) {
            return false;
        }
        return departmentRepository.existsById(departmentId);
    }

    public Doctor createDoctor(DoctorForm form) {
        Doctor doctor = new Doctor();
        applyForm(doctor, form);
        return doctorRepository.save(doctor);
    }

    public Optional<Doctor> updateDoctor(String id, DoctorForm form) {
        return doctorRepository.findById(id)
                .map(existingDoctor -> {
                    applyForm(existingDoctor, form);
                    return doctorRepository.save(existingDoctor);
                });
    }

    public boolean deleteDoctorById(String id) {
        if (!doctorRepository.existsById(id)) {
            return false;
        }
        doctorRepository.deleteById(id);
        return true;
    }

    private void applyForm(Doctor doctor, DoctorForm form) {
        doctor.setName(normalize(form.getName()));
        doctor.setSpecialty(normalize(form.getSpecialty()));
        doctor.setDepartmentId(normalize(form.getDepartmentId()));
        doctor.setImage(resolveImage(form.getImage()));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String resolveImage(String image) {
        String cleaned = normalize(image);
        return cleaned.isBlank() ? "/images/doctor-1.svg" : cleaned;
    }

    private DoctorCard toDoctorCard(Doctor doctor, Map<String, String> departmentsById) {
        return new DoctorCard(
                doctor.getId(),
                doctor.getName(),
                doctor.getSpecialty(),
                departmentsById.getOrDefault(doctor.getDepartmentId(), "Chua cap nhat"),
                doctor.getImage()
        );
    }

    private Map<String, String> getDepartmentMapByIds(Set<String> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return departmentRepository.findAllById(departmentIds)
                .stream()
                .collect(Collectors.toMap(Department::getId, Department::getName));
    }
}
