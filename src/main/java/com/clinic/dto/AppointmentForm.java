package com.clinic.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class AppointmentForm {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate appointmentDate;

    public AppointmentForm() {
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }
}
