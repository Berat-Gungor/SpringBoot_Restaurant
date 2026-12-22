package com.example.restaurant.repository;

import com.example.restaurant.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Doğru etiket: Bu bir veritabanı kapısıdır!
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

}