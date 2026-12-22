package com.example.restaurant.controller;
import com.example.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.restaurant.model.MenuItem;

@RestController
@RequestMapping(path="/api/menu")
public class MenuItemController {
    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }
    // Menüyü listeleme kapısı (GET)
    @GetMapping
    public List<MenuItem> getAllMenuItems() {
        return menuItemService.getAllMenuItems();
    }

    // Menüye yeni yemek ekleme kapısı (POST)
    @PostMapping
    public MenuItem createMenuItem(@Valid @RequestBody MenuItem menuItem) {
        return menuItemService.createMenuItem(menuItem);
    }

}
