package com.clinic.service;

import com.clinic.model.Patient;
import com.clinic.model.PatientRole;
import com.clinic.model.Role;
import com.clinic.repository.PatientRepository;
import com.clinic.repository.PatientRoleRepository;
import com.clinic.repository.RoleRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;
    private final PatientRoleRepository patientRoleRepository;
    private final RoleRepository roleRepository;

    public CustomUserDetailsService(
            PatientRepository patientRepository,
            PatientRoleRepository patientRoleRepository,
            RoleRepository roleRepository
    ) {
        this.patientRepository = patientRepository;
        this.patientRoleRepository = patientRoleRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Patient patient = patientRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Khong tim thay tai khoan: " + username));

        List<PatientRole> patientRoles = patientRoleRepository.findByPatientId(patient.getId());
        if (patientRoles.isEmpty()) {
            throw new UsernameNotFoundException("Tai khoan chua co quyen truy cap");
        }

        Set<String> roleIds = patientRoles.stream()
                .map(PatientRole::getRoleId)
                .collect(Collectors.toSet());

        String[] roleNames = roleRepository.findAllById(roleIds).stream()
                .map(Role::getName)
                .distinct()
                .toArray(String[]::new);

        if (roleNames.length == 0) {
            throw new UsernameNotFoundException("Tai khoan chua co quyen truy cap");
        }

        return User.withUsername(patient.getUsername())
                .password(patient.getPassword())
                .roles(roleNames)
                .build();
    }
}
