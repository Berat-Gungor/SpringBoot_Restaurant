package com.example.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserLoginDTO {

    @NotBlank(message = "E-posta boş bırakılamaz!")
    private String email;

    @NotBlank(message = "Şifre boş bırakılamaz!")
    private String password;
}