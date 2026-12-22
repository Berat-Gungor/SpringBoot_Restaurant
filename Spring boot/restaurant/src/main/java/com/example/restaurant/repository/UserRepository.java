package com.example.restaurant.repository;

import com.example.restaurant.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    User findByEmail(String email);
    // 🎯 Sadece bakiyeyi güncelleyen güvenli metot:
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.balance = :newBalance WHERE u.id = :userId")
    void updateBalance(@Param("userId") Long userId, @Param("newBalance") double newBalance);

}