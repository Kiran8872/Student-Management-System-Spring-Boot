package com.kiran.edutrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kiran.edutrack.dto.DashboardStatsDto;
import com.kiran.edutrack.dto.StudentMapper;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.entity.Student;
import com.kiran.edutrack.exception.DuplicateRegistrationNumberException;
import com.kiran.edutrack.exception.StudentNotFoundException;
import com.kiran.edutrack.repository.StudentRepository;
import com.kiran.edutrack.service.impl.StudentServiceImpl;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository, new StudentMapper());
    }

    @Test
    void createStudent_Success_NormalizesRegistrationNumber() {
        StudentRequestDto request = buildRequest("reg-2026-101");
        when(studentRepository.existsByRegistrationNumberIgnoreCase("REG-2026-101")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student saved = invocation.getArgument(0);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        StudentResponseDto result = studentService.createStudent(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRegistrationNumber()).isEqualTo("REG-2026-101");
        assertThat(result.getFullName()).isEqualTo("Aarav Sharma");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_DuplicateRegistration_ThrowsException() {
        StudentRequestDto request = buildRequest("REG-2026-101");
        when(studentRepository.existsByRegistrationNumberIgnoreCase("REG-2026-101")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
            .isInstanceOf(DuplicateRegistrationNumberException.class)
            .hasMessageContaining("REG-2026-101");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentById_Found_ReturnsDto() {
        Student student = buildEntity(5L, "REG-2026-005");
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        StudentResponseDto result = studentService.getStudentById(5L);

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getRegistrationNumber()).isEqualTo("REG-2026-005");
    }

    @Test
    void getStudentById_NotFound_ThrowsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
            .isInstanceOf(StudentNotFoundException.class)
            .hasMessageContaining("99");
    }

    @Test
    void updateStudent_Success_UpdatesFields() {
        Student existing = buildEntity(1L, "REG-2026-001");
        StudentRequestDto updateRequest = buildRequest("REG-2026-001");
        updateRequest.setFullName("Aarav K. Sharma");
        updateRequest.setDepartment("Data Science");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot("REG-2026-001", 1L)).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentResponseDto updated = studentService.updateStudent(1L, updateRequest);

        assertThat(updated.getFullName()).isEqualTo("Aarav K. Sharma");
        assertThat(updated.getDepartment()).isEqualTo("Data Science");
    }

    @Test
    void updateStudent_DuplicateRegistration_ThrowsException() {
        Student existing = buildEntity(1L, "REG-2026-001");
        StudentRequestDto updateRequest = buildRequest("REG-2026-002");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot("REG-2026-002", 1L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.updateStudent(1L, updateRequest))
            .isInstanceOf(DuplicateRegistrationNumberException.class)
            .hasMessageContaining("REG-2026-002");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void deleteStudent_Success() {
        Student existing = buildEntity(1L, "REG-2026-001");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(existing);
    }

    @Test
    void deleteStudent_NotFound_ThrowsException() {
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteStudent(404L))
            .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void getStudents_NormalizesBlankFilters() {
        Pageable pageable = PageRequest.of(0, 10);
        Student student = buildEntity(1L, "REG-2026-001");
        when(studentRepository.searchStudents(null, null, pageable))
            .thenReturn(new PageImpl<>(List.of(student), pageable, 1));

        Page<StudentResponseDto> page = studentService.getStudents("   ", " ", pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        verify(studentRepository).searchStudents(null, null, pageable);
    }

    @Test
    void getDashboardStats_AggregatesDatabaseCounts() {
        Student recent = buildEntity(1L, "REG-2026-001");
        when(studentRepository.count()).thenReturn(10L);
        when(studentRepository.countStudentsByDepartment()).thenReturn(List.of(
            new Object[] {"Computer Science", 6L},
            new Object[] {"Data Science", 4L}
        ));
        when(studentRepository.countByCreatedAtAfter(any(LocalDateTime.class))).thenReturn(3L);
        when(studentRepository.findTop5ByOrderByCreatedAtDesc()).thenReturn(List.of(recent));

        DashboardStatsDto stats = studentService.getDashboardStats();

        assertThat(stats.totalStudents()).isEqualTo(10L);
        assertThat(stats.totalDepartments()).isEqualTo(2L);
        assertThat(stats.recentRegistrationsCount()).isEqualTo(3L);
        assertThat(stats.departmentCounts()).hasSize(2);
        assertThat(stats.departmentCounts().get(0).percentage()).isEqualTo(60.0);
        assertThat(stats.recentStudents()).hasSize(1);
    }

    private StudentRequestDto buildRequest(String regNumber) {
        StudentRequestDto dto = new StudentRequestDto();
        dto.setRegistrationNumber(regNumber);
        dto.setFullName("Aarav Sharma");
        dto.setEmail("aarav@university.edu");
        dto.setPhoneNumber("+91 9876543210");
        dto.setDepartment("Computer Science");
        dto.setCourse("B.Tech Computer Science");
        dto.setYearOfStudy(3);
        dto.setDateOfBirth(LocalDate.of(2004, 5, 14));
        dto.setAddress("42 MG Road, Bengaluru");
        return dto;
    }

    private Student buildEntity(Long id, String regNumber) {
        Student student = new Student();
        student.setId(id);
        student.setRegistrationNumber(regNumber);
        student.setFullName("Aarav Sharma");
        student.setEmail("aarav@university.edu");
        student.setPhoneNumber("+91 9876543210");
        student.setDepartment("Computer Science");
        student.setCourse("B.Tech Computer Science");
        student.setYearOfStudy(3);
        student.setDateOfBirth(LocalDate.of(2004, 5, 14));
        student.setAddress("42 MG Road, Bengaluru");
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());
        return student;
    }
}
