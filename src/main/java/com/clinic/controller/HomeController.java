package com.clinic.controller;

import com.clinic.dto.DoctorCard;
import com.clinic.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private static final int PAGE_SIZE = 5;

    private final DoctorService doctorService;

    public HomeController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping({"/", "/home"})
    public String home(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            Model model
    ) {
        int currentPage = Math.max(page, 1);
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        Page<DoctorCard> doctorPage = doctorService.getDoctorsForHome(currentPage - 1, PAGE_SIZE, trimmedKeyword);

        model.addAttribute("doctorPage", doctorPage);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", doctorPage.getTotalPages());
        model.addAttribute("keyword", trimmedKeyword);

        return "home";
    }
}
