package com.klu.soa.service;

import com.klu.soa.dto.BookingRequest;
import com.klu.soa.entity.Booking;
import com.klu.soa.entity.Room;
import com.klu.soa.repository.BookingRepository;
import com.klu.soa.repository.RoomRepository;

import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public BookingService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository) {

        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    public Booking createBooking(BookingRequest request) {

        // Find room
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        // Check room status
        if (!"AVAILABLE".equalsIgnoreCase(room.getStatus())) {
            throw new RuntimeException("Room is not available");
        }

        // Validate dates
        if (request.getCheckIn() == null ||
                request.getCheckOut() == null) {

            throw new RuntimeException(
                    "Check-in and check-out dates are required");
        }

        if (!request.getCheckOut()
                .isAfter(request.getCheckIn())) {

            throw new RuntimeException(
                    "Check-out must be after check-in");
        }

        // Validate guests
        if (request.getGuests() <= 0) {
            throw new RuntimeException(
                    "Guests must be greater than zero");
        }

        // Check overlapping bookings
        List<Booking> overlapping =
                bookingRepository.findOverlappingBookings(
                        room.getId(),
                        request.getCheckIn(),
                        request.getCheckOut()
                );

        if (!overlapping.isEmpty()) {
            throw new RuntimeException(
                    "Room is already booked for selected dates");
        }

        // Calculate number of nights
        long nights = ChronoUnit.DAYS.between(
                request.getCheckIn(),
                request.getCheckOut()
        );

        // Calculate total amount
        double totalAmount =
                nights * room.getPricePerNight();

        // Create booking
        Booking booking = new Booking();

        booking.setCustomerName(
                request.getCustomerName());

        booking.setRoom(room);

        booking.setCheckIn(
                request.getCheckIn());

        booking.setCheckOut(
                request.getCheckOut());

        booking.setGuests(
                request.getGuests());

        booking.setTotalAmount(
                totalAmount);

        booking.setStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Booking not found"));
    }

    public void cancelBooking(Long id) {

        Booking booking = getBookingById(id);

        booking.setStatus("CANCELLED");

        bookingRepository.save(booking);
    }
}