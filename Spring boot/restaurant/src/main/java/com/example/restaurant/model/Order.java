package com.example.restaurant.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. İLİŞKİ: Bir sipariş sadece BİR masaya ait olabilir (Çoka Bir)
    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable restaurantTable;

    // 2. İLİŞKİ: Bir siparişte BİRDEN FAZLA yemek olabilir, bir yemek BİRDEN FAZLA siparişte geçebilir (Çoka Çok)
    @ManyToMany
    @JoinTable(
            name = "order_menu_items", // Arkada oluşacak ara tablonun adı
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "menu_item_id")
    )
    private List<MenuItem> menuItems;

    private double totalPrice; // Siparişin toplam tutarı

    private String status = "PREPARING"; // Varsayılan durum: Hazırlanıyor (Örn: PREPARING, PAID)
}