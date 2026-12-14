
package com.gateway.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class BookingController {

    @PostMapping("/bookings")
    public ResponseEntity<Map<String, Object>> createBooking(
            @RequestBody Map<String, Object> booking) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Booking created successfully",
                        "receivedData", booking
                ));
    }

    @PutMapping("/bookings/{id}")
    public Map<String, Object> updateBooking(
            @PathVariable Long id,
            @RequestBody Map<String, Object> booking) {

        return Map.of(
                "message", "Booking updated successfully",
                "bookingId", id,
                "updatedData", booking
        );
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Long id) {

        return ResponseEntity.noContent().build();
    }
}
