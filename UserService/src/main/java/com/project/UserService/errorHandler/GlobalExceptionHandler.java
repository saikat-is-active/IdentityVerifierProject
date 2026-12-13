package com.project.UserService.errorHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> userNotFoundException(UserNotFoundException ex)
    {
        System.out.println("User Not Found Or Not Verified!");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(KeyCloakServerError.class)
    public ResponseEntity<String> keycloakServerErrorException(KeyCloakServerError ex)
    {
        System.out.println("Something Error Occured In Keycloak!");
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<String> duplicateUserException(DuplicateUserException ex)
    {
        System.out.println("User Already Exist!");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
    }
}
