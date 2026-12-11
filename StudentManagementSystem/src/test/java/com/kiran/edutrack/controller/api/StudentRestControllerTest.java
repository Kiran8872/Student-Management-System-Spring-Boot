package com.kiran.edutrack.controller.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kiran.edutrack.config.SecurityConfig;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.exception.DuplicateRegistrationNumberException;
import com.kiran.edutrack.exception.RestExceptionHandler;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(StudentRestController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class StudentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @Test
    void apiEndpoints_Unauthenticated_ReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/students").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void createStudent_ValidPayload_Returns201Created() throws Exception {
        StudentRequestDto request = validRequest("REG-2026-010");
        StudentResponseDto response = sampleResponse(10L, "REG-2026-010");
        when(studentService.createStudent(any(StudentRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/students")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.registrationNumber").value("REG-2026-010"));
    }

    @Test
    void createStudent_InvalidPayload_Returns400WithFieldErrors() throws Exception {
        StudentRequestDto invalid = new StudentRequestDto();
        invalid.setRegistrationNumber("");
        invalid.setEmail("bad-email");

        mockMvc.perform(post("/api/students")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.validationErrors.email").exists())
            .andExpect(jsonPath("$.validationErrors.fullName").exists());
    }

    @Test
    void createStudent_DuplicateRegistration_Returns409Conflict() throws Exception {
        StudentRequestDto request = validRequest("REG-2026-010");
        when(studentService.createStudent(any(StudentRequestDto.class)))
            .thenThrow(new DuplicateRegistrationNumberException("REG-2026-010"));

        mockMvc.perform(post("/api/students")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getAllAndSearchStudents_Returns200PagedResponse() throws Exception {
        StudentResponseDto response = sampleResponse(1L, "REG-2026-001");
        when(studentService.getStudents(eq("Aarav"), eq("Computer Science"), any()))
            .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/students/search")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .param("keyword", "Aarav")
                .param("department", "Computer Science"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.content[0].fullName").value("Aarav Sharma"));
    }

    @Test
    void getStudentById_NotFound_Returns404() throws Exception {
        when(studentService.getStudentById(999L)).thenThrow(new StudentNotFoundException(999L));

        mockMvc.perform(get("/api/students/999").with(httpBasic("testadmin", "TestPass#2026")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateStudent_ValidPayload_Returns200Ok() throws Exception {
        StudentRequestDto request = validRequest("REG-2026-001");
        StudentResponseDto updated = sampleResponse(1L, "REG-2026-001");
        when(studentService.updateStudent(eq(1L), any(StudentRequestDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/students/1")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void deleteStudent_ValidId_Returns200Ok() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/students/1").with(httpBasic("testadmin", "TestPass#2026")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    private StudentRequestDto validRequest(String regNo) {
        StudentRequestDto dto = new StudentRequestDto();
        dto.setRegistrationNumber(regNo);
        dto.setFullName("Aarav Sharma");
        dto.setEmail("aarav@university.edu");
        dto.setPhoneNumber("+91 9876543210");
        dto.setDepartment("Computer Science");
        dto.setCourse("B.Tech CS");
        dto.setYearOfStudy(3);
        dto.setDateOfBirth(LocalDate.of(2004, 5, 14));
        dto.setAddress("42 MG Road, Bengaluru");
        return dto;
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
