package com.kiran.edutrack.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.kiran.edutrack.config.SecurityConfig;
import com.kiran.edutrack.dto.StudentMapper;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.exception.DuplicateRegistrationNumberException;
import com.kiran.edutrack.exception.MvcExceptionHandler;
import com.kiran.edutrack.exception.StudentNotFoundException;
import com.kiran.edutrack.service.StudentService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
@Import({SecurityConfig.class, StudentMapper.class, MvcExceptionHandler.class})
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void listStudents_Unauthenticated_RedirectsToLogin() throws Exception {
        mockMvc.perform(get("/students"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    }

    @Test
    void listStudents_Authenticated_ReturnsStudentsView() throws Exception {
        StudentResponseDto sample = sampleResponse(1L, "REG-2026-001");
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));
        when(studentService.getStudents(eq(""), eq(""), any()))
            .thenReturn(new PageImpl<>(List.of(sample), PageRequest.of(0, 8), 1));

        mockMvc.perform(get("/students").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("students"))
            .andExpect(model().attributeExists("studentPage", "students", "departments"));
    }

    @Test
    void viewStudentDetails_Found_RendersDetailsView() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));
        when(studentService.getStudentById(1L)).thenReturn(sampleResponse(1L, "REG-2026-001"));

        mockMvc.perform(get("/students/1").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("student-details"))
            .andExpect(model().attributeExists("student"));
    }

    @Test
    void viewStudentDetails_NotFound_RendersErrorView() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of());
        when(studentService.getStudentById(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/students/99").with(user("admin").roles("ADMIN")))
            .andExpect(status().isNotFound())
            .andExpect(view().name("error"))
            .andExpect(model().attribute("statusCode", 404));
    }

    @Test
    void showEditForm_And_UpdateStudent_Success() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));
        when(studentService.getStudentById(1L)).thenReturn(sampleResponse(1L, "REG-2026-001"));
        when(studentService.updateStudent(eq(1L), any(StudentRequestDto.class)))
            .thenReturn(sampleResponse(1L, "REG-2026-001"));

        mockMvc.perform(get("/students/edit/1").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("student-form"))
            .andExpect(model().attribute("isEdit", true));

        mockMvc.perform(post("/students/edit/1")
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-2026-001")
                .param("fullName", "Aarav Sharma")
                .param("email", "aarav@university.edu")
                .param("phoneNumber", "+91 9876543210")
                .param("department", "Computer Science")
                .param("course", "B.Tech CS")
                .param("yearOfStudy", "3")
                .param("dateOfBirth", "2004-05-14")
                .param("address", "42 MG Road, Bengaluru"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/students"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void createStudent_ValidData_RedirectsWithSuccessMessage() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));
        when(studentService.createStudent(any(StudentRequestDto.class)))
            .thenReturn(sampleResponse(1L, "REG-2026-001"));

        mockMvc.perform(post("/students")
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-2026-001")
                .param("fullName", "Aarav Sharma")
                .param("email", "aarav@university.edu")
                .param("phoneNumber", "+91 9876543210")
                .param("department", "Computer Science")
                .param("course", "B.Tech CS")
                .param("yearOfStudy", "3")
                .param("dateOfBirth", "2004-05-14")
                .param("address", "42 MG Road, Bengaluru"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/students"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void createStudent_InvalidValidation_ReturnsFormWithFieldErrors() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));

        mockMvc.perform(post("/students")
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "")
                .param("fullName", "")
                .param("email", "not-an-email")
                .param("phoneNumber", "abc")
                .param("department", "")
                .param("course", "")
                .param("yearOfStudy", "9")
                .param("dateOfBirth", "2035-01-01")
                .param("address", "12"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-form"))
            .andExpect(model().attributeHasFieldErrors(
                "student", "registrationNumber", "fullName", "email", "phoneNumber", "yearOfStudy", "dateOfBirth"
            ));
    }

    @Test
    void createStudent_DuplicateRegistration_ReturnsFormWithError() throws Exception {
        when(studentService.getAllDepartments()).thenReturn(List.of("Computer Science"));
        when(studentService.createStudent(any(StudentRequestDto.class)))
            .thenThrow(new DuplicateRegistrationNumberException("REG-2026-001"));

        mockMvc.perform(post("/students")
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-2026-001")
                .param("fullName", "Aarav Sharma")
                .param("email", "aarav@university.edu")
                .param("phoneNumber", "+91 9876543210")
                .param("department", "Computer Science")
                .param("course", "B.Tech CS")
                .param("yearOfStudy", "3")
                .param("dateOfBirth", "2004-05-14")
                .param("address", "42 MG Road, Bengaluru"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-form"))
            .andExpect(model().attributeHasFieldErrors("student", "registrationNumber"));
    }

    @Test
    void deleteStudent_Authenticated_DeletesAndRedirects() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(post("/students/delete/1")
                .with(user("admin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/students"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(studentService).deleteStudent(1L);
    }

    private StudentResponseDto sampleResponse(Long id, String regNo) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(id);
        dto.setRegistrationNumber(regNo);
        dto.setFullName("Aarav Sharma");
        dto.setEmail("aarav@university.edu");
        dto.setPhoneNumber("+91 9876543210");
        dto.setDepartment("Computer Science");
        dto.setCourse("B.Tech CS");
        dto.setYearOfStudy(3);
        dto.setDateOfBirth(LocalDate.of(2004, 5, 14));
        dto.setAddress("42 MG Road, Bengaluru");
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }
}
