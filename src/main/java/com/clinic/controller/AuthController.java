package com.clinic.controller;

import com.clinic.dto.RegisterForm;
import com.clinic.service.PatientAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final PatientAccountService patientAccountService;

    public AuthController(PatientAccountService patientAccountService) {
        this.patientAccountService = patientAccountService;
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @ModelAttribute("registerForm") RegisterForm registerForm,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String validationError = validateRegisterForm(registerForm);
        if (validationError != null) {
            model.addAttribute("errorMessage", validationError);
            return "auth/register";
        }

        String registerError = patientAccountService.registerPatient(registerForm);
        if (registerError != null) {
            model.addAttribute("errorMessage", registerError);
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Dang ky thanh cong. Vui long dang nhap.");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            Model model
    ) {
        if (error != null) {
            model.addAttribute("errorMessage", "Sai username hoac password.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Ban da dang xuat.");
        }
        return "auth/login";
    }

    private String validateRegisterForm(RegisterForm form) {
        if (form == null) {
            return "Du lieu dang ky khong hop le.";
        }

        if (isBlank(form.getUsername())) {
            return "Username khong duoc de trong.";
        }
        if (form.getUsername().trim().length() < 4) {
            return "Username phai co it nhat 4 ky tu.";
        }
        if (isBlank(form.getPassword())) {
            return "Password khong duoc de trong.";
        }
        if (form.getPassword().trim().length() < 6) {
            return "Password phai co it nhat 6 ky tu.";
        }
        if (isBlank(form.getEmail())) {
            return "Email khong duoc de trong.";
        }
        if (!form.getEmail().contains("@")) {
            return "Email khong hop le.";
        }

        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
