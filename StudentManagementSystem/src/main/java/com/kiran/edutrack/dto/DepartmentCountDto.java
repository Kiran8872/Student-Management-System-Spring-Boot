package com.kiran.edutrack.dto;

public record DepartmentCountDto(
    String department,
    long count,
    double percentage
) {
}
