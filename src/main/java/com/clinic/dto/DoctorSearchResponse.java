package com.clinic.dto;

import java.util.List;

public record DoctorSearchResponse(
        List<DoctorCard> doctors,
        int currentPage,
        int totalPages,
        long totalElements,
        String keyword
) {
}
