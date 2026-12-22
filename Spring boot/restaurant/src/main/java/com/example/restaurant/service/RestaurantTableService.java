package com.example.restaurant.service;

import com.example.restaurant.model.RestaurantTable;
import com.example.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RestaurantTableService {

    private final RestaurantTableRepository tableRepository;

    // Constructor Injection ile repository'yi bağlıyoruz
    public RestaurantTableService(RestaurantTableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    // 1. Yeni Masa Ekleme metodu
    public RestaurantTable createTable(RestaurantTable table) {
        // Aynı masa numarasıyla iki masa açılmasın diye kontrol yapıyoruz
        if (tableRepository.existsByTableNumber(table.getTableNumber())) {
            throw new RuntimeException("Bu masa numarası zaten mevcut!");
        }
        return tableRepository.save(table);
    }

    // 2. Tüm Masaları Listeleme metodu
    public List<RestaurantTable> getAllTables() {
        return tableRepository.findAll();
    }
}