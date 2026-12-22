package com.example.restaurant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*; // Doğrulama süzgeçleri için ekledik
import lombok.Data;

@Data
@Entity
@Table(name="menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // Yemek adı boş geçilemez ve mantıklı bir uzunlukta olmalı
    @NotBlank(message = "Yemek adı boş bırakılamaz!")
    @Size(min = 2, max = 50, message = "Yemek adı en az 2, en fazla 50 karakter olmalıdır!")
    private String name;

    // Açıklama boş bırakılamaz
    @NotBlank(message = "Yemek açıklaması boş bırakılamaz!")
    private String description;

    // Yemek fiyatı eksi değer olamaz, en az 0.0 olmalı
    @Min(value = 0, message = "Yemek fiyatı 0'dan küçük olamaz!")
    private double price;
}