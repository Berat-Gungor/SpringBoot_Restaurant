package com.example.restaurant.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequestDTO {
    private Long tableId;         // Hangi masa sipariş veriyor?
    private List<Long> menuItemIds; // İstenen yemeklerin ID listesi (Örn: [1, 3, 3])
}