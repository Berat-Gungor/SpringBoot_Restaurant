package com.example.restaurant.service;

import com.example.restaurant.dto.UserLoginDTO;
import com.example.restaurant.dto.UserResponseDTO;
import com.example.restaurant.dto.UserSaveDTO;
import com.example.restaurant.model.User;
import com.example.restaurant.repository.UserRepository;
import com.example.restaurant.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder; // 🎯 Şifreleme kütüphanesi eklendi
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder; // 🎯 Şifreleme makinesi enjekte edildi

    // 🎯 Constructor güncellendi
    public UserService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO login(UserLoginDTO loginDTO) {
        User user = userRepository.findByEmail(loginDTO.getEmail());

        if (user == null) {
            throw new RuntimeException("E-posta veya şifre hatalı!");
        }

        // 🎯 ESKİ HALİ: if (!user.getPassword().equals(loginDTO.getPassword()))
        // 🎯 GÜNCEL HALİ: Şifreler hash'lendiği için makinenin .matches() kontrolü kullanıldı
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("E-posta veya şifre hatalı!");
        }

        // 🎫 Giriş başarılıysa token üretiyoruz
        String token = jwtService.generateToken(user.getEmail());

        UserResponseDTO responseDTO = convertToResponseDTO(user);
        responseDTO.setToken(token); // Kutunun içine bileti koyduk

        return responseDTO;
    }

    public UserResponseDTO createUser(UserSaveDTO saveDTO) {
        User user = new User();

        user.setName(saveDTO.getName()); // Talend'den gelen ismi aldık, kullanıcının adına yazdık.
        user.setRole("CUSTOMER");        // Rolü de sabit olarak CUSTOMER (Müşteri) yaptık.
        user.setEmail(saveDTO.getEmail());

        // 🎯 Şifre doğrudan değil, encode edilerek (şifrelenerek) veritabanına kaydediliyor
        user.setPassword(passwordEncoder.encode(saveDTO.getPassword()));

        user.setBalance(0.0);

        User savedUser = userRepository.save(user);
        return convertToResponseDTO(savedUser);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public void addBalance(Long id, double amount) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setBalance(user.getBalance());
        return dto;
    }
}