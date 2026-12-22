package com.example.restaurant.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponseDTO {
    private Long id;
    private String name;
    private String email;
    private double balance;
    private String token; // 🎯 Token alanımız eklendi
}