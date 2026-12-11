package com.kiran.edutrack.dto;

import com.kiran.edutrack.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public Student toEntity(StudentRequestDto dto) {
        Student student = new Student();
        updateEntity(student, dto);
        return student;
    }

    public void updateEntity(Student student, StudentRequestDto dto) {
        student.setRegistrationNumber(dto.getRegistrationNumber());
        student.setFullName(dto.getFullName());
        student.setEmail(dto.getEmail());
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setDepartment(dto.getDepartment());
        student.setCourse(dto.getCourse());
        student.setYearOfStudy(dto.getYearOfStudy());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setAddress(dto.getAddress());
    }

    public StudentResponseDto toResponseDto(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setRegistrationNumber(student.getRegistrationNumber());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setDepartment(student.getDepartment());
        dto.setCourse(student.getCourse());
        dto.setYearOfStudy(student.getYearOfStudy());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setAddress(student.getAddress());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());
        return dto;
    }

    public StudentRequestDto toRequestDto(StudentResponseDto response) {
        StudentRequestDto dto = new StudentRequestDto();
        dto.setId(response.getId());
        dto.setRegistrationNumber(response.getRegistrationNumber());
        dto.setFullName(response.getFullName());
        dto.setEmail(response.getEmail());
        dto.setPhoneNumber(response.getPhoneNumber());
        dto.setDepartment(response.getDepartment());
        dto.setCourse(response.getCourse());
        dto.setYearOfStudy(response.getYearOfStudy());
        dto.setDateOfBirth(response.getDateOfBirth());
        dto.setAddress(response.getAddress());
        return dto;
    }
}
