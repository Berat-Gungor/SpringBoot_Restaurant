package com.example.restaurant.controller;

import com.example.restaurant.dto.UserLoginDTO;
import com.example.restaurant.dto.UserResponseDTO; // Dışarıya temiz veri dönerken
import com.example.restaurant.dto.UserSaveDTO;     // Dışarıdan veri alırken (Yeni ekledik)
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.example.restaurant.service.UserService;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // 1. Tüm kullanıcıları listeleme kapısı (GET isteği) - Burası zaten doğruydu
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    // DEĞİŞİKLİK BURADA: 2. Kullanıcı ekleme kapısı (POST isteği)
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserSaveDTO saveDTO) {
        // 1. Talend'den gelen veriyi artık direkt korumalı kutu (UserSaveDTO) ile karşılıyoruz.
        // 2. @Valid kelimesi sayesinde UserSaveDTO içindeki @NotBlank, @Size kuralları tıkır tıkır çalışıyor.
        UserResponseDTO savedUser = userService.createUser(saveDTO);

        // 3. Talend ekranına da şifresi gizlenmiş temiz kutuyu geri basıyoruz.
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }
    // UserController.java içine eklenecek login kapısı

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        // 1. Talend'den gelen e-posta ve şifreyi süzgeçten geçirip servise yolluyoruz
        UserResponseDTO loggedInUser = userService.login(loginDTO);

        // 2. Giriş başarılıysa 200 OK koduyla birlikte kullanıcının şifresiz bilgilerini dönüyoruz
        return new ResponseEntity<>(loggedInUser, HttpStatus.OK);
    }
    // 💰 Kullanıcıya Bakiye Yükleme Kapısı (PUT)
    @PutMapping("/{id}/balance")
    public ResponseEntity<String> addBalance(@PathVariable Long id, @RequestParam double amount) {
        // Önce UserService içindeki bakiye yükleme metodunu tetikliyoruz
        userService.addBalance(id, amount);
        return new ResponseEntity<>("Bakiye başarıyla yüklendi! Yüklenen Miktar: " + amount + " TL", HttpStatus.OK);
    }
}