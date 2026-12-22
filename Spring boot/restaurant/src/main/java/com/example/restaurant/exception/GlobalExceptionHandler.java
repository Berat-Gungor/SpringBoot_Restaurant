package com.example.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice // Spring'e bu sınıfın tüm projeyi izleyen bir hata avcısı olduğunu söyler
public class GlobalExceptionHandler {

    // Projenin herhangi bir yerinde RuntimeException fırlarsa burası tetiklenir
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {

        // 1. Bizim temiz hata kalıbımızı oluşturuyoruz (400 Bad Request kodu ile)
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage() // Service'te yazdığın "Bu e-posta zaten var!" mesajı buraya gelir
        );

        // 2. Talend veya Postman'e bu temiz nesneyi fırlatıyoruz
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {

        // 1. Spring'in fırlattığı karmaşık hata listesinden, kullanıcının çiğnediği İLK kuralın mesajını çekiyoruz
        String defaultMessage = ex.getBindingResult().getFieldError().getDefaultMessage();

        // 2. O mesajı alıp bizim temiz ErrorResponse kutumuza koyuyoruz (400 Bad Request koduyla)
        ErrorResponse error = new ErrorResponse(400, defaultMessage);

        // 3. Kutuyu paketleyip Talend'e fırlatıyoruz
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);

    }
}