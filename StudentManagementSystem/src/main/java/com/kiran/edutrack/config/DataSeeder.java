package com.kiran.edutrack.config;

import com.kiran.edutrack.entity.Student;
import com.kiran.edutrack.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StudentRepository studentRepository;
    private final boolean seedEnabled;

    public DataSeeder(
        StudentRepository studentRepository,
        @Value("${app.seed.enabled:true}") boolean seedEnabled
    ) {
        this.studentRepository = studentRepository;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || studentRepository.count() > 0) {
            return;
        }

        List<Student> sampleStudents = List.of(
            buildStudent("REG-2026-001", "Aarav Sharma", "aarav.sharma@university.edu", "+91 9876543210",
                "Computer Science", "B.Tech Computer Science", 3, LocalDate.of(2004, 5, 14),
                "42 MG Road, Bengaluru, Karnataka"),
            buildStudent("REG-2026-002", "Priya Nair", "priya.nair@university.edu", "+91 9823456781",
                "Information Technology", "B.Tech Information Technology", 2, LocalDate.of(2005, 8, 22),
                "18 Park Street, Kochi, Kerala"),
            buildStudent("REG-2026-003", "Rohan Deshmukh", "rohan.deshmukh@university.edu", "+91 9765432109",
                "Data Science", "B.Sc Data Science", 4, LocalDate.of(2003, 11, 3),
                "71 FC Road, Pune, Maharashtra"),
            buildStudent("REG-2026-004", "Ananya Iyer", "ananya.iyer@university.edu", "+91 9911223344",
                "Computer Science", "M.Tech Software Engineering", 1, LocalDate.of(2002, 2, 19),
                "15 Anna Salai, Chennai, Tamil Nadu"),
            buildStudent("REG-2026-005", "Vikram Reddy", "vikram.reddy@university.edu", "+91 9849012345",
                "Electronics & Communication", "B.Tech ECE", 3, LocalDate.of(2004, 9, 27),
                "88 Jubilee Hills, Hyderabad, Telangana"),
            buildStudent("REG-2026-006", "Sneha Kulkarni", "sneha.kulkarni@university.edu", "+91 9730112233",
                "Mechanical Engineering", "B.E Mechanical Engineering", 2, LocalDate.of(2005, 1, 10),
                "29 Shivaji Nagar, Nagpur, Maharashtra")
        );

        studentRepository.saveAll(sampleStudents);
        log.info("Seeded {} initial student records into empty database", sampleStudents.size());
    }

    private Student buildStudent(
        String registrationNumber,
        String fullName,
        String email,
        String phoneNumber,
        String department,
        String course,
        int yearOfStudy,
        LocalDate dateOfBirth,
        String address
    ) {
        Student student = new Student();
        student.setRegistrationNumber(registrationNumber);
        student.setFullName(fullName);
        student.setEmail(email);
        student.setPhoneNumber(phoneNumber);
        student.setDepartment(department);
        student.setCourse(course);
        student.setYearOfStudy(yearOfStudy);
        student.setDateOfBirth(dateOfBirth);
        student.setAddress(address);
        return student;
    }
}
