package com.kiran.edutrack.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.kiran.edutrack.entity.Student;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void saveAndSearchStudents_FiltersByKeywordAndDepartment() {
        studentRepository.save(createStudent("REG-101", "Aarav Sharma", "Computer Science"));
        studentRepository.save(createStudent("REG-102", "Priya Nair", "Data Science"));
        studentRepository.save(createStudent("REG-103", "Ananya Iyer", "Computer Science"));

        Page<Student> byName = studentRepository.searchStudents(
            "aarav",
            null,
            PageRequest.of(0, 10, Sort.by("fullName").ascending())
        );
        assertThat(byName.getTotalElements()).isEqualTo(1);
        assertThat(byName.getContent().get(0).getRegistrationNumber()).isEqualTo("REG-101");

        Page<Student> byRegAndDept = studentRepository.searchStudents(
            "REG-10",
            "Computer Science",
            PageRequest.of(0, 10, Sort.by("registrationNumber").ascending())
        );
        assertThat(byRegAndDept.getTotalElements()).isEqualTo(2);
    }

    @Test
    void existsByRegistrationNumberIgnoreCase_DetectsDuplicates() {
        Student saved = studentRepository.save(createStudent("REG-201", "Vikram Reddy", "Electronics & Communication"));

        assertThat(studentRepository.existsByRegistrationNumberIgnoreCase("reg-201")).isTrue();
        assertThat(studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot("REG-201", saved.getId())).isFalse();
        assertThat(studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot("REG-201", saved.getId() + 1)).isTrue();
    }

    @Test
    void saveDuplicateRegistrationNumber_ViolatesUniqueConstraint() {
        studentRepository.saveAndFlush(createStudent("REG-301", "First Student", "Computer Science"));

        assertThatThrownBy(() -> studentRepository.saveAndFlush(
            createStudent("REG-301", "Duplicate Student", "Computer Science")
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void countStudentsByDepartment_ReturnsGroupedCounts() {
        studentRepository.save(createStudent("REG-401", "Student One", "Computer Science"));
        studentRepository.save(createStudent("REG-402", "Student Two", "Computer Science"));
        studentRepository.save(createStudent("REG-403", "Student Three", "Mechanical Engineering"));

        List<Object[]> counts = studentRepository.countStudentsByDepartment();

        assertThat(counts).hasSize(2);
        assertThat(counts.get(0)[0]).isEqualTo("Computer Science");
        assertThat(((Number) counts.get(0)[1]).longValue()).isEqualTo(2L);
    }

    private Student createStudent(String regNo, String fullName, String department) {
        Student student = new Student();
        student.setRegistrationNumber(regNo);
        student.setFullName(fullName);
        student.setEmail(regNo.toLowerCase() + "@university.edu");
        student.setPhoneNumber("+91 9876543210");
        student.setDepartment(department);
        student.setCourse("B.Tech " + department);
        student.setYearOfStudy(2);
        student.setDateOfBirth(LocalDate.of(2004, 4, 15));
        student.setAddress("123 Campus Avenue, Bengaluru");
        return student;
    }
}
