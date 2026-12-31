package com.amtics.backend.restaurant;

import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RestaurantController {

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
}
