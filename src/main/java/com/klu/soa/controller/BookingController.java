package com.klu.soa.controller;

import com.klu.soa.dto.BookingRequest;
import com.klu.soa.entity.Booking;
import com.klu.soa.service.BookingService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Booking createBooking(
            @RequestBody BookingRequest request) {

        return bookingService.createBooking(request);
    }

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public Booking getBooking(
            @PathVariable Long id) {

        return bookingService.getBookingById(id);
    }

    @PutMapping("/{id}/cancel")
    public String cancelBooking(
            @PathVariable Long id) {

        bookingService.cancelBooking(id);

        return "Booking cancelled successfully";
    }
}