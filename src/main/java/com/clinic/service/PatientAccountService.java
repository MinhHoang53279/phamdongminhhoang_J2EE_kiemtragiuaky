package com.clinic.service;

import com.clinic.dto.RegisterForm;
import com.clinic.model.Patient;
import com.clinic.model.PatientRole;
import com.clinic.model.Role;
import com.clinic.repository.PatientRepository;
import com.clinic.repository.PatientRoleRepository;
import com.clinic.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientAccountService {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PATIENT = "PATIENT";

    private final PatientRepository patientRepository;
    private final PatientRoleRepository patientRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientAccountService(
            PatientRepository patientRepository,
            PatientRoleRepository patientRoleRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.patientRepository = patientRepository;
        this.patientRoleRepository = patientRoleRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerPatient(RegisterForm form) {
        String username = normalize(form.getUsername());
        String password = normalize(form.getPassword());
        String email = normalize(form.getEmail());

        if (patientRepository.existsByUsername(username)) {
            return "Username da ton tai.";
        }
        if (patientRepository.existsByEmail(email)) {
            return "Email da duoc su dung.";
        }

        Patient patient = new Patient(username, passwordEncoder.encode(password), email);
        Patient savedPatient = patientRepository.save(patient);

        ensureRole(savedPatient, ROLE_PATIENT);

        return null;
    }

    public Patient createGooglePatientIfMissing(String email, String displayName) {
        String cleanedEmail = normalize(email).toLowerCase(Locale.ROOT);
        if (cleanedEmail.isBlank()) {
            throw new IllegalArgumentException("Tai khoan Google khong co email hop le.");
        }

        Patient patient = patientRepository.findByEmail(cleanedEmail)
                .orElseGet(() -> {
                    String generatedUsername = buildUniqueUsername(displayName, cleanedEmail);
                    Patient newPatient = new Patient(
                            generatedUsername,
                            passwordEncoder.encode(UUID.randomUUID().toString()),
                            cleanedEmail
                    );
                    return patientRepository.save(newPatient);
                });

        ensureRole(patient, ROLE_PATIENT);
        return patient;
    }

    public Optional<Patient> findPatientByUsername(String username) {
        return patientRepository.findByUsername(username);
    }

    public Role getOrCreateRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));
    }

    public Patient createAccountIfMissing(String username, String password, String email, String roleName) {
        Patient patient = patientRepository.findByUsername(username)
                .orElseGet(() -> {
                    Patient newPatient = new Patient(username, passwordEncoder.encode(password), email);
                    return patientRepository.save(newPatient);
                });

        ensureRole(patient, roleName);

        return patient;
    }

    private void ensureRole(Patient patient, String roleName) {
        Role role = getOrCreateRole(roleName);
        if (!patientRoleRepository.existsByPatientIdAndRoleId(patient.getId(), role.getRoleId())) {
            patientRoleRepository.save(new PatientRole(patient.getId(), role.getRoleId()));
        }
    }

    private String buildUniqueUsername(String displayName, String email) {
        String base = normalize(displayName);
        if (base.isBlank()) {
            int atIndex = email.indexOf('@');
            base = atIndex > 0 ? email.substring(0, atIndex) : email;
        }

        base = base.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._-]", ".")
                .replaceAll("\\.+", ".")
                .replaceAll("^\\.|\\.$", "");

        if (base.isBlank()) {
            base = "patient";
        }

        String candidate = base;
        int suffix = 1;
        while (patientRepository.existsByUsername(candidate)) {
            candidate = base + suffix;
            suffix += 1;
        }

        return candidate;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
