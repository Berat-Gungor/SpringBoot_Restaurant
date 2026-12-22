package com.example.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email; // 🎯 Bu importun olduğundan emin ol
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSaveDTO {

    @NotBlank(message = "İsim alanı boş bırakılamaz!")
    @Size(min = 2, message = "İsim en az 2 karakter olmalıdır!")
    private String name;

    @NotBlank(message = "E-posta alanı boş bırakılamaz!")
    @Email(message = "Lütfen geçerli bir e-posta formatı giriniz (Örn: ali@mail.com)!") // 🎯 İŞTE EKSİK OLAN KURAL BUYDU!
    private String email;

    @NotBlank(message = "Şifre alanı boş bırakılamaz!")
    @Size(min = 4, message = "Şifre en az 4 karakter olmalıdır!")
    private String password;
}