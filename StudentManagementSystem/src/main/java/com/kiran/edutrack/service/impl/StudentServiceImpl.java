package com.kiran.edutrack.service.impl;

import com.kiran.edutrack.dto.DashboardStatsDto;
import com.kiran.edutrack.dto.DepartmentCountDto;
import com.kiran.edutrack.dto.StudentMapper;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.entity.Student;
import com.kiran.edutrack.exception.DuplicateRegistrationNumberException;
import com.kiran.edutrack.exception.StudentNotFoundException;
import com.kiran.edutrack.repository.StudentRepository;
import com.kiran.edutrack.service.StudentService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    @Override
    public Page<StudentResponseDto> getStudents(String keyword, String department, Pageable pageable) {
        String normalizedKeyword = normalizeFilter(keyword);
        String normalizedDepartment = normalizeFilter(department);
        return studentRepository
            .searchStudents(normalizedKeyword, normalizedDepartment, pageable)
            .map(studentMapper::toResponseDto);
    }

    @Override
    public StudentResponseDto getStudentById(Long id) {
        Student student = findStudentOrThrow(id);
        return studentMapper.toResponseDto(student);
    }

    @Override
    @Transactional
    public StudentResponseDto createStudent(StudentRequestDto requestDto) {
        String regNumber = normalizeRegistrationNumber(requestDto.getRegistrationNumber());
        if (studentRepository.existsByRegistrationNumberIgnoreCase(regNumber)) {
            throw new DuplicateRegistrationNumberException(regNumber);
        }
        Student student = studentMapper.toEntity(requestDto);
        student.setRegistrationNumber(regNumber);
        Student saved = studentRepository.save(student);
        return studentMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto) {
        Student existingStudent = findStudentOrThrow(id);
        String regNumber = normalizeRegistrationNumber(requestDto.getRegistrationNumber());
        if (studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(regNumber, id)) {
            throw new DuplicateRegistrationNumberException(regNumber);
        }
        studentMapper.updateEntity(existingStudent, requestDto);
        existingStudent.setRegistrationNumber(regNumber);
        Student updated = studentRepository.save(existingStudent);
        return studentMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        studentRepository.delete(student);
    }

    @Override
    public DashboardStatsDto getDashboardStats() {
        long totalStudents = studentRepository.count();
        List<Object[]> rawCounts = studentRepository.countStudentsByDepartment();

        List<DepartmentCountDto> departmentCounts = rawCounts.stream()
            .map(row -> {
                String dept = (String) row[0];
                long count = ((Number) row[1]).longValue();
                double percentage = totalStudents > 0
                    ? Math.round((count * 1000.0) / totalStudents) / 10.0
                    : 0.0;
                return new DepartmentCountDto(dept, count, percentage);
            })
            .toList();

        long recentCount = studentRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(7));
        List<StudentResponseDto> recentStudents = studentRepository.findTop5ByOrderByCreatedAtDesc()
            .stream()
            .map(studentMapper::toResponseDto)
            .toList();

        return new DashboardStatsDto(
            totalStudents,
            departmentCounts.size(),
            recentCount,
            departmentCounts,
            recentStudents
        );
    }

    @Override
    public List<String> getAllDepartments() {
        return studentRepository.findDistinctDepartments();
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeRegistrationNumber(String registrationNumber) {
        return registrationNumber == null ? "" : registrationNumber.trim().toUpperCase();
    }
}
