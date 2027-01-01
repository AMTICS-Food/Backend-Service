package com.amtics.backend.restaurant;

import com.amtics.backend.user.AuthUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RestaurantController {
    public record ItemRequest(
            @NotBlank
            String name,
            @Min(100)
            @Max(1000000)
            int pricePaise,
            boolean available) {}

    private final RestaurantRepository restaurants;
    private final MenuItemRepository menu;

    public RestaurantController(RestaurantRepository restaurants, MenuItemRepository menu) {
        this.restaurants = restaurants;
        this.menu = menu;
    }
    // Public
    @GetMapping("/restaurants")
    public List<Restaurant> list() {
        return restaurants.findByApproved(true);
    }

    @GetMapping("/restaurants/{id}/menu")
    public List<MenuItem> menu(@PathVariable Long id) {
        restaurants.findById(id).filter(Restaurant::isApproved)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
        return menu.findByRestaurantId(id);
    }

    // Restaurant owner
    @GetMapping("/owner/menu")
    public List<MenuItem> myMenu(@AuthenticationPrincipal AuthUser me) {
        return menu.findByRestaurantId(mine(me).getId());
    }

    @PostMapping("/owner/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem add(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody ItemRequest body) {
        MenuItem item = new MenuItem(mine(me).getId());
        item.update(body.name().trim(), body.pricePaise(), body.available());
        return menu.save(item);
    }

    @PutMapping("/owner/menu/{itemId}")
    @Transactional
    public MenuItem edit(@AuthenticationPrincipal AuthUser me, @PathVariable Long itemId,
                         @Valid @RequestBody ItemRequest body) {
        Long restaurantId = mine(me).getId();
        MenuItem item = menu.findById(itemId).filter(i -> i.getRestaurantId().equals(restaurantId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        item.update(body.name().trim(), body.pricePaise(), body.available());
        return item;
    }

    // Admin
    @GetMapping("/admin/restaurants/pending")
    public List<Restaurant> pending() { return restaurants.findByApproved(false); }

    @PostMapping("/admin/restaurants/{id}/approve")
    @Transactional
    public Restaurant approve(@PathVariable Long id) {
        Restaurant r = restaurants.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
        r.approve();
        return r;
    }

    private Restaurant mine(AuthUser me) {
        return restaurants.findByOwnerId(me.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No restaurant"));
    }
}
