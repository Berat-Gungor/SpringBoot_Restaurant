package com.example.restaurant.controller;

import com.example.restaurant.dto.OrderRequestDTO;
import com.example.restaurant.model.Order;
import com.example.restaurant.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Sipariş oluşturma kapısı (POST)
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequestDTO request) {
        // DTO'nun içindeki temiz verileri alıp servis katmanına paslıyoruz
        Order createdOrder = orderService.createOrder(request.getTableId(), request.getMenuItemIds());
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }
    // Hesap ödeme kapısı (PUT)
    @PutMapping("/{orderId}/pay")
    public ResponseEntity<Order> payOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        Order paidOrder = orderService.payOrder(orderId, userId);
        return new ResponseEntity<>(paidOrder, HttpStatus.OK);
    }
}