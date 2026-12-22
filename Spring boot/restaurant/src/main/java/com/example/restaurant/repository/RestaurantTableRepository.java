package com.example.restaurant.repository;

import com.example.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    // Masa numarasına göre kontrol yapabilmek için ileride lazım olacak:
    boolean existsByTableNumber(String tableNumber);
}