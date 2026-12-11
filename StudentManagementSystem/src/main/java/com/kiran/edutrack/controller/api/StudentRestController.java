package com.kiran.edutrack.controller.api;

import com.kiran.edutrack.dto.ApiResponse;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.service.StudentService;
import com.kiran.edutrack.util.PaginationUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponseDto>> createStudent(
        @Valid @RequestBody StudentRequestDto requestDto
    ) {
        StudentResponseDto created = studentService.createStudent(requestDto);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.ok("Student created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<StudentResponseDto>>> getAllStudents(
        @RequestParam(defaultValue = "") String keyword,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return fetchStudentsPage(keyword, department, page, size, sortBy, sortDir);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<StudentResponseDto>>> searchStudents(
        @RequestParam(defaultValue = "") String keyword,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return fetchStudentsPage(keyword, department, page, size, sortBy, sortDir);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getStudentById(@PathVariable Long id) {
        StudentResponseDto student = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.ok("Student retrieved successfully", student));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> updateStudent(
        @PathVariable Long id,
        @Valid @RequestBody StudentRequestDto requestDto
    ) {
        StudentResponseDto updated = studentService.updateStudent(id, requestDto);
        return ResponseEntity.ok(ApiResponse.ok("Student updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.ok("Student deleted successfully", null));
    }

    private ResponseEntity<ApiResponse<Page<StudentResponseDto>>> fetchStudentsPage(
        String keyword,
        String department,
        int page,
        int size,
        String sortBy,
        String sortDir
    ) {
        Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
        Page<StudentResponseDto> result = studentService.getStudents(keyword, department, pageable);
        return ResponseEntity.ok(ApiResponse.ok("Students retrieved successfully", result));
    }
}
