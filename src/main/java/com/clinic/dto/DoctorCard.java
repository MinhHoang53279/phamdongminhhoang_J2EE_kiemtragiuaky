package com.clinic.dto;

public record DoctorCard(
        String id,
        String name,
        String specialty,
        String department,
        String image
) {
}
