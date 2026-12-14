package com.gateway.backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

@RestController
public class MovieController {

    @GetMapping("/movies")
    public Map<String, Object> getMovies(
            @RequestParam(required = false) String city) {

        return Map.of(
                "service", "Movie Backend",
                "city", city == null ? "all" : city,
                "message", "Movies retrieved successfully"
        );
    }
}