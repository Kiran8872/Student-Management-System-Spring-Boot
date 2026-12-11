package com.kiran.edutrack;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.kiran.edutrack.entity.Student;
import com.kiran.edutrack.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndFunctionalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    @Test
    void passwordEncoder_UsesBCryptAndHashesConfiguredPassword() {
        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
        UserDetails admin = userDetailsService.loadUserByUsername("testadmin");
        assertThat(admin.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("TestPass#2026", admin.getPassword())).isTrue();
    }

    @Test
    void unauthorizedUsers_CannotAccessOrModifyProtectedRoutes() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/students")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/students/new")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/students").with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/students/edit/1").with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/students/delete/1").with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/api/students")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/students/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/students/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void webForms_RequireCsrfToken() throws Exception {
        mockMvc.perform(post("/students")
                .with(user("testadmin").roles("ADMIN"))
                .param("registrationNumber", "REG-CSRF-1"))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/students/delete/1")
                .with(user("testadmin").roles("ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test
    void loginAndLogoutFlow_AuthenticatesAndInvalidatesSession() throws Exception {
        mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", "testadmin")
                .param("password", "wrong-password"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));

        MvcResult loginResult = mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", "testadmin")
                .param("password", "TestPass#2026"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/dashboard"))
            .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/dashboard").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"));

        mockMvc.perform(post("/logout").session(session).with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/dashboard").session(session))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    }

    @Test
    void endToEndMvcCrudSearchPaginationAndDuplicateHandling() throws Exception {
        // 1. Add two students
        mockMvc.perform(post("/students")
                .with(user("testadmin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-E2E-001")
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

        mockMvc.perform(post("/students")
                .with(user("testadmin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-E2E-002")
                .param("fullName", "Priya Nair")
                .param("email", "priya@university.edu")
                .param("phoneNumber", "+91 9823456781")
                .param("department", "Data Science")
                .param("course", "B.Sc Data Science")
                .param("yearOfStudy", "2")
                .param("dateOfBirth", "2005-08-22")
                .param("address", "18 Park Street, Kochi"))
            .andExpect(status().is3xxRedirection());

        assertThat(studentRepository.count()).isEqualTo(2);

        // 2. Duplicate registration number rejected
        mockMvc.perform(post("/students")
                .with(user("testadmin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "reg-e2e-001")
                .param("fullName", "Duplicate Student")
                .param("email", "dup@university.edu")
                .param("phoneNumber", "+91 9876500000")
                .param("department", "Computer Science")
                .param("course", "B.Tech CS")
                .param("yearOfStudy", "1")
                .param("dateOfBirth", "2005-01-01")
                .param("address", "10 Main Road, Pune"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-form"))
            .andExpect(model().attributeHasFieldErrors("student", "registrationNumber"));

        // 3. Search, filter, and pagination
        mockMvc.perform(get("/students")
                .with(user("testadmin").roles("ADMIN"))
                .param("keyword", "Aarav")
                .param("department", "Computer Science")
                .param("page", "0")
                .param("size", "1")
                .param("sortBy", "fullName")
                .param("sortDir", "asc"))
            .andExpect(status().isOk())
            .andExpect(view().name("students"))
            .andExpect(model().attributeExists("studentPage"));

        Student aarav = studentRepository.findByRegistrationNumberIgnoreCase("REG-E2E-001").orElseThrow();

        // 4. View details and edit
        mockMvc.perform(get("/students/" + aarav.getId()).with(user("testadmin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("student-details"));

        mockMvc.perform(post("/students/edit/" + aarav.getId())
                .with(user("testadmin").roles("ADMIN"))
                .with(csrf())
                .param("registrationNumber", "REG-E2E-001")
                .param("fullName", "Aarav K. Sharma")
                .param("email", "aarav@university.edu")
                .param("phoneNumber", "+91 9876543210")
                .param("department", "Computer Science")
                .param("course", "B.Tech CS")
                .param("yearOfStudy", "4")
                .param("dateOfBirth", "2004-05-14")
                .param("address", "42 MG Road, Bengaluru"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/students"));

        assertThat(studentRepository.findById(aarav.getId()).orElseThrow().getFullName())
            .isEqualTo("Aarav K. Sharma");

        // 5. Delete via POST
        mockMvc.perform(post("/students/delete/" + aarav.getId())
                .with(user("testadmin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/students"));

        assertThat(studentRepository.findById(aarav.getId())).isEmpty();
    }

    @Test
    void endToEndRestApiCrudAndErrorHandling() throws Exception {
        String createJson = """
            {
              "registrationNumber": "REG-API-001",
              "fullName": "Rohan Deshmukh",
              "email": "rohan@university.edu",
              "phoneNumber": "+91 9765432109",
              "department": "Data Science",
              "course": "B.Sc Data Science",
              "yearOfStudy": 4,
              "dateOfBirth": "2003-11-03",
              "address": "71 FC Road, Pune"
            }
            """;

        mockMvc.perform(post("/api/students")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.registrationNumber").value("REG-API-001"));

        // Duplicate via REST returns 409 Conflict
        mockMvc.perform(post("/api/students")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));

        Long id = studentRepository.findByRegistrationNumberIgnoreCase("REG-API-001").orElseThrow().getId();

        // Update via PUT
        String updateJson = """
            {
              "registrationNumber": "REG-API-001",
              "fullName": "Rohan V. Deshmukh",
              "email": "rohan.v@university.edu",
              "phoneNumber": "+91 9765432109",
              "department": "Data Science",
              "course": "M.Sc Data Science",
              "yearOfStudy": 1,
              "dateOfBirth": "2003-11-03",
              "address": "71 FC Road, Pune"
            }
            """;

        mockMvc.perform(put("/api/students/" + id)
                .with(httpBasic("testadmin", "TestPass#2026"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.fullName").value("Rohan V. Deshmukh"));

        // Search via REST
        mockMvc.perform(get("/api/students/search")
                .with(httpBasic("testadmin", "TestPass#2026"))
                .param("keyword", "Rohan"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.totalElements").value(1));

        // Delete via REST then verify 404
        mockMvc.perform(delete("/api/students/" + id)
                .with(httpBasic("testadmin", "TestPass#2026")))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/students/" + id)
                .with(httpBasic("testadmin", "TestPass#2026")))
            .andExpect(status().isNotFound());
    }
}
