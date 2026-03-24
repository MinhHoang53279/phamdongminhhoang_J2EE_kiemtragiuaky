package com.clinic.dto;

import java.time.LocalDate;

public record AppointmentView(
        String doctorName,
        String departmentName,
        LocalDate appointmentDate,
        String doctorImage
) {
}
