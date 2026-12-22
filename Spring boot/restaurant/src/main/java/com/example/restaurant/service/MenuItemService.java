package com.example.restaurant.service;

import com.example.restaurant.model.MenuItem;
import com.example.restaurant.repository.MenuItemRepository;
import org.springframework.stereotype.Service; // Bu import eklendi
import java.util.List;

@Service // En kritik etiket: Spring bunu hafızaya alacak!
public class MenuItemService {

    private final MenuItemRepository menuItemRepository; // final eklendi

    public MenuItemService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    // Küçük harfle başlayacak şekilde düzeltildi (getAllMenuItems)
    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    public MenuItem createMenuItem(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }
}