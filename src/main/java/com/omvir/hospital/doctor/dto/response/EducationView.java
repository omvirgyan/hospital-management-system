package com.omvir.hospital.doctor.dto.response;

public record EducationView(Long id, Long doctorId, String degree, String institution,
                            Integer graduationYear, String description) {}
