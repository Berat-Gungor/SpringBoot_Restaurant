package com.example.restaurant.service;

import com.example.restaurant.model.MenuItem;
import com.example.restaurant.model.Order;
import com.example.restaurant.model.RestaurantTable;
import com.example.restaurant.repository.MenuItemRepository;
import com.example.restaurant.repository.OrderRepository;
import com.example.restaurant.repository.RestaurantTableRepository;
import com.example.restaurant.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    // Constructor (Yeni eklenenle birlikte 4 tane olacak):
    public OrderService(OrderRepository orderRepository,
                        RestaurantTableRepository tableRepository,
                        MenuItemRepository menuItemRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.tableRepository = tableRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    // 🚀 Sipariş Oluşturma ve Hesaplama Metodu
    public Order createOrder(Long tableId, List<Long> menuItemIds) {

        // 1. Masayı veritabanından buluyoruz
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new RuntimeException("Masa bulunamadı!"));

        // 2. KONTROL: Masa zaten doluysa yeni sipariş açtırma!
        if (!table.isAvailable()) {
            throw new RuntimeException("Bu masa şu an dolu, önce hesabın ödenmesi lazım!");
        }

        // 3. Gönderilen yemek ID'lerine göre gerçek yemekleri veritabanından çekiyoruz
        List<MenuItem> itemsToOrder = new ArrayList<>();
        double calculatedTotalPrice = 0.0;

        for (Long itemId : menuItemIds) {
            MenuItem item = menuItemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("Yemek bulunamadı! ID: " + itemId));

            itemsToOrder.add(item);
            calculatedTotalPrice += item.getPrice(); // Fiyatları üst üste ekliyoruz
        }

        // 4. Masayı artık DOLU (false) hale getiriyoruz ve kaydediyoruz
        table.setAvailable(false);
        tableRepository.save(table);

        // 5. Sipariş nesnemizi toparlıyoruz
        Order order = new Order();
        order.setRestaurantTable(table);
        order.setMenuItems(itemsToOrder);
        order.setTotalPrice(calculatedTotalPrice); // Otomatik hesaplanan toplam fiyat
        order.setStatus("PREPARING");

        // 6. Siparişi veritabanına kaydedip uçuruyoruz
        return orderRepository.save(order);
    }

    // 💰 Hesabı Ödeme ve Bakiye Düşme Metodu
    public Order payOrder(Long orderId, Long userId) {
        // 1. Siparişi bul
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sipariş bulunamadı!"));

        if ("PAID".equals(order.getStatus())) {
            throw new RuntimeException("Bu sipariş zaten ödenmiş!");
        }

        // 2. Müşteriyi bul
        com.example.restaurant.model.User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı!"));

        // 3. KONTROL: Paran yetiyor mu kardeş?
        if (user.getBalance() < order.getTotalPrice()) {
            throw new RuntimeException("Yetersiz bakiye! Hesap: " + order.getTotalPrice() +
                    " TL, Sizin Bakiyeniz: " + user.getBalance() + " TL");
        }

        // 4. PARAYI DÜŞ (Yeni güvenli metotla direkt SQL üzerinden sadece bakiyeyi güncelliyoruz)
        double newBalance = user.getBalance() - order.getTotalPrice();
        userRepository.updateBalance(userId, newBalance);

        // 5. MASAYI BOŞALT
        RestaurantTable table = order.getRestaurantTable();
        table.setAvailable(true);
        tableRepository.save(table);

        // 6. SİPARİŞİ GÜNCELLE
        order.setStatus("PAID");

        return orderRepository.save(order);
    }
}