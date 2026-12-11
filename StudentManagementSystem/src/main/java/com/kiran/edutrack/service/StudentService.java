package com.kiran.edutrack.service;

import com.kiran.edutrack.dto.DashboardStatsDto;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    Page<StudentResponseDto> getStudents(String keyword, String department, Pageable pageable);

    StudentResponseDto getStudentById(Long id);

    StudentResponseDto createStudent(StudentRequestDto requestDto);

    StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto);

    void deleteStudent(Long id);

    DashboardStatsDto getDashboardStats();

    List<String> getAllDepartments();
}
