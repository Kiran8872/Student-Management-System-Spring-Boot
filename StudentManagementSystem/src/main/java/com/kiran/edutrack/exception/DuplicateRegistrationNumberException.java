package com.kiran.edutrack.exception;

public class DuplicateRegistrationNumberException extends RuntimeException {

    public DuplicateRegistrationNumberException(String registrationNumber) {
        super("A student with registration number '" + registrationNumber + "' already exists");
    }
}
