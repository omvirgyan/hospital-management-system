package com.omvir.hospital.appointment.enums;

public enum AppointmentStatus {
    BOOKED,
    CONFIRMED,
    CANCELLED,
    COMPLETED,
    NO_SHOW;

    public boolean isActive() {
        return this == BOOKED || this == CONFIRMED;
    }
}