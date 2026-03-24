package com.clinic.controller;

import com.clinic.dto.DoctorForm;
import com.clinic.model.Doctor;
import com.clinic.service.DoctorService;
import com.clinic.service.ImageStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/doctors")
public class AdminDoctorController {

    private static final String DOCTOR_LIST_VIEW = "admin/doctor-list";
    private static final String DOCTOR_FORM_VIEW = "admin/doctor-form";
    private static final String DEFAULT_IMAGE = "/images/doctor-1.svg";

    private final DoctorService doctorService;
    private final ImageStorageService imageStorageService;

    public AdminDoctorController(DoctorService doctorService, ImageStorageService imageStorageService) {
        this.doctorService = doctorService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("doctors", doctorService.getDoctorsForAdmin());
        return DOCTOR_LIST_VIEW;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("doctorForm", new DoctorForm());
        populateFormModel(model, false, null);
        return DOCTOR_FORM_VIEW;
    }

    @PostMapping
    public String create(
            @ModelAttribute("doctorForm") DoctorForm doctorForm,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String errorMessage = validateDoctorForm(doctorForm);
        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
            populateFormModel(model, false, null);
            return DOCTOR_FORM_VIEW;
        }

        if (!doctorService.departmentExists(doctorForm.getDepartmentId())) {
            model.addAttribute("errorMessage", "Khoa khong hop le.");
            populateFormModel(model, false, null);
            return DOCTOR_FORM_VIEW;
        }

        try {
            doctorForm.setImage(resolveImagePath(doctorForm.getImage(), imageFile, DEFAULT_IMAGE));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            populateFormModel(model, false, null);
            return DOCTOR_FORM_VIEW;
        }

        doctorService.createDoctor(doctorForm);
        redirectAttributes.addFlashAttribute("successMessage", "Tao bac si thanh cong.");
        return "redirect:/admin/doctors";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable("id") String id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Optional<Doctor> doctorOptional = doctorService.findDoctorById(id);
        if (doctorOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si can sua.");
            return "redirect:/admin/doctors";
        }

        model.addAttribute("doctorForm", DoctorForm.fromDoctor(doctorOptional.get()));
        populateFormModel(model, true, id);
        return DOCTOR_FORM_VIEW;
    }

    @PostMapping("/{id}/update")
    public String update(
            @PathVariable("id") String id,
            @ModelAttribute("doctorForm") DoctorForm doctorForm,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String errorMessage = validateDoctorForm(doctorForm);
        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
            populateFormModel(model, true, id);
            return DOCTOR_FORM_VIEW;
        }

        if (!doctorService.departmentExists(doctorForm.getDepartmentId())) {
            model.addAttribute("errorMessage", "Khoa khong hop le.");
            populateFormModel(model, true, id);
            return DOCTOR_FORM_VIEW;
        }

        Optional<Doctor> existingDoctor = doctorService.findDoctorById(id);
        if (existingDoctor.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si can cap nhat.");
            return "redirect:/admin/doctors";
        }

        try {
            doctorForm.setImage(resolveImagePath(doctorForm.getImage(), imageFile, existingDoctor.get().getImage()));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            populateFormModel(model, true, id);
            return DOCTOR_FORM_VIEW;
        }

        Optional<Doctor> updatedDoctor = doctorService.updateDoctor(id, doctorForm);
        if (updatedDoctor.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si can cap nhat.");
            return "redirect:/admin/doctors";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat bac si thanh cong.");
        return "redirect:/admin/doctors";
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable("id") String id,
            RedirectAttributes redirectAttributes
    ) {
        boolean deleted = doctorService.deleteDoctorById(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "Xoa bac si thanh cong.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Khong tim thay bac si de xoa.");
        }
        return "redirect:/admin/doctors";
    }

    private void populateFormModel(Model model, boolean editMode, String doctorId) {
        model.addAttribute("departments", doctorService.getAllDepartments());
        model.addAttribute("editMode", editMode);
        model.addAttribute("pageTitle", editMode ? "Update Doctor" : "Create Doctor");
        model.addAttribute("submitText", editMode ? "Update" : "Create");
        model.addAttribute("formAction", editMode
                ? "/admin/doctors/" + doctorId + "/update"
                : "/admin/doctors");
    }

    private String validateDoctorForm(DoctorForm doctorForm) {
        if (doctorForm == null) {
            return "Du lieu bac si khong hop le.";
        }
        if (isBlank(doctorForm.getName())) {
            return "Ten bac si khong duoc de trong.";
        }
        if (isBlank(doctorForm.getSpecialty())) {
            return "Chuyen khoa khong duoc de trong.";
        }
        if (isBlank(doctorForm.getDepartmentId())) {
            return "Vui long chon khoa.";
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String resolveImagePath(String imageInput, MultipartFile imageFile, String fallbackImage) {
        if (imageFile != null && !imageFile.isEmpty()) {
            String uploadedImagePath = imageStorageService.storeDoctorImage(imageFile);
            if (!isBlank(uploadedImagePath)) {
                return uploadedImagePath;
            }
        }

        if (!isBlank(imageInput)) {
            return imageInput.trim();
        }

        if (!isBlank(fallbackImage)) {
            return fallbackImage.trim();
        }

        return DEFAULT_IMAGE;
    }
}
