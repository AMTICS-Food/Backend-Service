package com.amtics.backend.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
public class AuthController {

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
