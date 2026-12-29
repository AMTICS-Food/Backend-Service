package com.amtics.backend.user;

import com.amtics.backend.restaurant.Restaurant;
import com.amtics.backend.restaurant.RestaurantRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record Register(
            @NotBlank @Email
            String email,
            @NotBlank @Size(min = 8, max = 60)
            String password) {}

    public record RegisterRestaurant(
            @NotBlank @Email
            String email,
            @NotBlank @Size(min = 8, max = 60)
            String password,
            @NotBlank
            String restaurantName) {}

    public record Me(
            Long id,
            String email,
            Role role) {}

    private final UserRepository users;
    private final RestaurantRepository restaurants;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, RestaurantRepository restaurants, PasswordEncoder encoder) {
        this.users = users;
        this.restaurants = restaurants;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Me register(@Valid @RequestBody Register body) {
        return create(body.email(), body.password(), Role.STUDENT);
    }

    @PostMapping("/register-restaurant")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Me registerRestaurant(@Valid @RequestBody RegisterRestaurant body) {
        Me me = create(body.email(), body.password(), Role.OWNER);
        restaurants.save(new Restaurant(body.restaurantName().trim(), me.id()));
        return me;
    }

    @GetMapping("/me")
    public Me me(@AuthenticationPrincipal AuthUser me) {
        return new Me(me.id(), me.email(), me.role());
    }

    private Me create(String email, String password, Role role) {
        String clean = email.toLowerCase(Locale.ROOT);
        if (users.existsByEmail(clean)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = users.save(new User(clean, encoder.encode(password), role));
        return new Me(u.getId(), u.getEmail(), u.getRole());
    }
}
