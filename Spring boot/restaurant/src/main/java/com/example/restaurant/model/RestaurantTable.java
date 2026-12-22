package com.example.restaurant.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "restaurant_tables")
@Data
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tableNumber; // Örn: "Masa-1", "Masa-2", "Bahce-3"

    @Column(nullable = false)
    private boolean isAvailable = true; // Yeni açılan masa varsayılan olarak boştur (true)
}