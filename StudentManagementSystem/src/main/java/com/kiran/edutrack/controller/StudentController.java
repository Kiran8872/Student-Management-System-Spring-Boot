package com.kiran.edutrack.controller;

import com.kiran.edutrack.dto.StudentMapper;
import com.kiran.edutrack.dto.StudentRequestDto;
import com.kiran.edutrack.dto.StudentResponseDto;
import com.kiran.edutrack.exception.DuplicateRegistrationNumberException;
import com.kiran.edutrack.service.StudentService;
import com.kiran.edutrack.util.PaginationUtils;
import jakarta.validation.Valid;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final List<String> STANDARD_DEPARTMENTS = List.of(
        "Computer Science",
        "Information Technology",
        "Data Science",
        "Electronics & Communication",
        "Mechanical Engineering",
        "Civil Engineering",
        "Electrical Engineering",
        "Business Administration"
    );

    private final StudentService studentService;
    private final StudentMapper studentMapper;

    public StudentController(StudentService studentService, StudentMapper studentMapper) {
        this.studentService = studentService;
        this.studentMapper = studentMapper;
    }

    @ModelAttribute("departmentOptions")
    public List<String> departmentOptions() {
        Set<String> merged = new LinkedHashSet<>(STANDARD_DEPARTMENTS);
        merged.addAll(studentService.getAllDepartments());
        return List.copyOf(merged);
    }

    @GetMapping
    public String listStudents(
        @RequestParam(defaultValue = "") String keyword,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "8") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir,
        Model model
    ) {
        String safeSortBy = PaginationUtils.resolveSortField(sortBy);
        String safeSortDir = PaginationUtils.resolveSortDirection(sortDir);
        Pageable pageable = PaginationUtils.createPageable(page, size, safeSortBy, safeSortDir);
        Page<StudentResponseDto> studentPage = studentService.getStudents(keyword, department, pageable);

        model.addAttribute("studentPage", studentPage);
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("sortBy", safeSortBy);
        model.addAttribute("sortDir", safeSortDir);
        model.addAttribute("size", pageable.getPageSize());
        model.addAttribute("departments", studentService.getAllDepartments());
        model.addAttribute("activePage", "students");
        return "students";
    }

    @GetMapping("/{id}")
    public String viewStudentDetails(@PathVariable Long id, Model model) {
        StudentResponseDto student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("activePage", "students");
        return "student-details";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new StudentRequestDto());
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "add-student");
        return "student-form";
    }

    @PostMapping
    public String createStudent(
        @Valid @ModelAttribute("student") StudentRequestDto studentRequest,
        BindingResult bindingResult,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add-student");
            return "student-form";
        }
        try {
            StudentResponseDto created = studentService.createStudent(studentRequest);
            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Student '" + created.getFullName() + "' (" + created.getRegistrationNumber() + ") registered successfully."
            );
            return "redirect:/students";
        } catch (DuplicateRegistrationNumberException ex) {
            bindingResult.rejectValue("registrationNumber", "duplicate", ex.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add-student");
            return "student-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        StudentResponseDto existing = studentService.getStudentById(id);
        model.addAttribute("student", studentMapper.toRequestDto(existing));
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "students");
        return "student-form";
    }

    @PostMapping("/edit/{id}")
    public String updateStudent(
        @PathVariable Long id,
        @Valid @ModelAttribute("student") StudentRequestDto studentRequest,
        BindingResult bindingResult,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        studentRequest.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "students");
            return "student-form";
        }
        try {
            StudentResponseDto updated = studentService.updateStudent(id, studentRequest);
            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Student '" + updated.getFullName() + "' updated successfully."
            );
            return "redirect:/students";
        } catch (DuplicateRegistrationNumberException ex) {
            bindingResult.rejectValue("registrationNumber", "duplicate", ex.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "students");
            return "student-form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student record deleted successfully.");
        return "redirect:/students";
    }
}
