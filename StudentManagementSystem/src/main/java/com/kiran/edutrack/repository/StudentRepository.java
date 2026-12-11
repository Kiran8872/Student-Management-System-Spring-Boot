package com.kiran.edutrack.repository;

import com.kiran.edutrack.entity.Student;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);

    Optional<Student> findByRegistrationNumberIgnoreCase(String registrationNumber);

    @Query("""
        SELECT s FROM Student s
        WHERE (:keyword IS NULL OR :keyword = ''
               OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(s.registrationNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(s.course) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:department IS NULL OR :department = ''
               OR LOWER(s.department) = LOWER(:department))
        """)
    Page<Student> searchStudents(
        @Param("keyword") String keyword,
        @Param("department") String department,
        Pageable pageable
    );

    @Query("SELECT s.department, COUNT(s) FROM Student s GROUP BY s.department ORDER BY COUNT(s) DESC, s.department ASC")
    List<Object[]> countStudentsByDepartment();

    List<Student> findTop5ByOrderByCreatedAtDesc();

    long countByCreatedAtAfter(LocalDateTime dateTime);

    @Query("SELECT DISTINCT s.department FROM Student s ORDER BY s.department ASC")
    List<String> findDistinctDepartments();
}
