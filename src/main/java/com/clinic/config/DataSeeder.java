package com.clinic.config;

import com.clinic.model.Department;
import com.clinic.model.Doctor;
import com.clinic.repository.DepartmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.service.PatientAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientAccountService patientAccountService;

    public DataSeeder(
            DepartmentRepository departmentRepository,
            DoctorRepository doctorRepository,
            PatientAccountService patientAccountService
    ) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientAccountService = patientAccountService;
    }

    @Override
    public void run(String... args) {
        seedRolesAndAccounts();
        Map<String, String> departmentIds = seedDepartments();
        seedDoctors(departmentIds);
    }

    private void seedRolesAndAccounts() {
        patientAccountService.getOrCreateRole(PatientAccountService.ROLE_ADMIN);
        patientAccountService.getOrCreateRole(PatientAccountService.ROLE_PATIENT);

        patientAccountService.createAccountIfMissing(
                "admin",
                "admin123",
                "admin@clinic.local",
                PatientAccountService.ROLE_ADMIN
        );
    }

    private Map<String, String> seedDepartments() {
        if (departmentRepository.count() == 0) {
            List<Department> departments = List.of(
                    new Department("Khoa Noi"),
                    new Department("Khoa Ngoai"),
                    new Department("Khoa Tim Mach"),
                    new Department("Khoa Nhi"),
                    new Department("Khoa Than Kinh")
            );
            departmentRepository.saveAll(departments);
        }

        Map<String, String> departmentIds = new HashMap<>();
        for (Department department : departmentRepository.findAll()) {
            departmentIds.put(department.getName(), department.getId());
        }
        return departmentIds;
    }

    private void seedDoctors(Map<String, String> departmentIds) {
        if (doctorRepository.count() > 0) {
            return;
        }

        List<Doctor> doctors = List.of(
                new Doctor("TS.BS Nguyen Hoang Anh", "/images/doctor-1.svg", "Noi tong quat", departmentIds.get("Khoa Noi")),
                new Doctor("BS Le Minh Chau", "/images/doctor-2.svg", "Tieu hoa", departmentIds.get("Khoa Noi")),
                new Doctor("BS Tran Quang Huy", "/images/doctor-3.svg", "Chan thuong chinh hinh", departmentIds.get("Khoa Ngoai")),
                new Doctor("BS Do Thi Ngoc", "/images/doctor-4.svg", "Phau thuat noi soi", departmentIds.get("Khoa Ngoai")),
                new Doctor("PGS.TS.BS Pham Duc Long", "/images/doctor-5.svg", "Tim mach can thiep", departmentIds.get("Khoa Tim Mach")),
                new Doctor("BS Hoang Yen Nhi", "/images/doctor-6.svg", "Nhi tong quat", departmentIds.get("Khoa Nhi")),
                new Doctor("BS Vu Bao Tram", "/images/doctor-1.svg", "So sinh", departmentIds.get("Khoa Nhi")),
                new Doctor("TS.BS Bui Quoc Khanh", "/images/doctor-2.svg", "Dot quy", departmentIds.get("Khoa Than Kinh")),
                new Doctor("BS Phan Gia Bao", "/images/doctor-3.svg", "Noi tiet", departmentIds.get("Khoa Noi")),
                new Doctor("BS Mai Thu Hien", "/images/doctor-4.svg", "Nhip tim hoc", departmentIds.get("Khoa Tim Mach")),
                new Doctor("BS Dang Tuan Kiet", "/images/doctor-5.svg", "Cot song", departmentIds.get("Khoa Ngoai")),
                new Doctor("BS Nguyen Bao Chi", "/images/doctor-6.svg", "Dau than kinh", departmentIds.get("Khoa Than Kinh"))
        );

        doctorRepository.saveAll(doctors);
    }
}
