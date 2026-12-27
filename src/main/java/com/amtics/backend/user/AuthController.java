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
}
