package com.clinic.controller;

import com.clinic.dto.DoctorCard;
import com.clinic.dto.DoctorSearchResponse;
import com.clinic.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorApiController {

    private static final int PAGE_SIZE = 5;

    private final DoctorService doctorService;

    public DoctorApiController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/search")
    public DoctorSearchResponse search(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "keyword", defaultValue = "") String keyword
    ) {
        int currentPage = Math.max(page, 1);
        String trimmedKeyword = keyword == null ? "" : keyword.trim();

        Page<DoctorCard> doctorPage = doctorService.getDoctorsForHome(currentPage - 1, PAGE_SIZE, trimmedKeyword);
        if (doctorPage.getTotalPages() > 0 && currentPage > doctorPage.getTotalPages()) {
            currentPage = doctorPage.getTotalPages();
            doctorPage = doctorService.getDoctorsForHome(currentPage - 1, PAGE_SIZE, trimmedKeyword);
        }

        return new DoctorSearchResponse(
                doctorPage.getContent(),
                currentPage,
                doctorPage.getTotalPages(),
                doctorPage.getTotalElements(),
                trimmedKeyword
        );
    }
}
