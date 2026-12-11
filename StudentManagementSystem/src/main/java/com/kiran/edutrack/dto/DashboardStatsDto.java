package com.kiran.edutrack.dto;

import java.util.List;

public record DashboardStatsDto(
    long totalStudents,
    long totalDepartments,
    long recentRegistrationsCount,
    List<DepartmentCountDto> departmentCounts,
    List<StudentResponseDto> recentStudents
) {
}
