package com.fitness.userservice.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Email is required, it should not be empty!")
    @Email(message = "Email format is not valid!")
    private String email;
    private String keycloakId;
    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password length should be at least 6 characters!")
    private String password;

    private String firstName;
    private String lastName;
}
