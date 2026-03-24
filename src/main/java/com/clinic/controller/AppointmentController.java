package com.clinic.controller;

import com.clinic.dto.AppointmentForm;
import com.clinic.dto.DoctorCard;
import com.clinic.service.AppointmentService;
import com.clinic.service.DoctorService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
public class AppointmentController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public AppointmentController(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/enroll/doctors/{doctorId}")
    public String showEnrollForm(
            @PathVariable("doctorId") String doctorId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Optional<DoctorCard> doctorOptional = doctorService.findDoctorCardById(doctorId);
        if (doctorOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si de dat lich.");
            return "redirect:/home";
        }

        if (!model.containsAttribute("appointmentForm")) {
            model.addAttribute("appointmentForm", new AppointmentForm());
        }
        model.addAttribute("doctor", doctorOptional.get());
        model.addAttribute("minDate", LocalDate.now());

        return "appointments/enroll";
    }

    @PostMapping("/enroll/doctors/{doctorId}")
    public String createAppointment(
            @PathVariable("doctorId") String doctorId,
            @ModelAttribute("appointmentForm") AppointmentForm appointmentForm,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Optional<DoctorCard> doctorOptional = doctorService.findDoctorCardById(doctorId);
        if (doctorOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si de dat lich.");
            return "redirect:/home";
        }

        try {
            appointmentService.createAppointment(doctorId, authentication.getName(), appointmentForm.getAppointmentDate());
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("doctor", doctorOptional.get());
            model.addAttribute("minDate", LocalDate.now());
            return "appointments/enroll";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Dat lich thanh cong.");
        return "redirect:/my-appointments";
    }

    @GetMapping("/my-appointments")
    public String myAppointments(Authentication authentication, Model model) {
        model.addAttribute("appointments", appointmentService.getAppointmentsForPatient(authentication.getName()));
        return "appointments/my-appointments";
    }
}
