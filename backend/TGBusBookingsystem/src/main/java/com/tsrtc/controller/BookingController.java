package com.tsrtc.controller;

import com.tsrtc.dto.BookingRequest;
import com.tsrtc.model.Booking;
import com.tsrtc.model.Bus;
import com.tsrtc.model.BookingStatus;
import com.tsrtc.repository.BookingRepository;
import com.tsrtc.repository.BusRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:5173") // Allow frontend access
public class BookingController {

    private final BookingRepository bookingRepository;
    private final BusRepository busRepository;

    public BookingController(BookingRepository bookingRepository, BusRepository busRepository) {
        this.bookingRepository = bookingRepository;
        this.busRepository = busRepository;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {

        // 1️⃣ Check bus exists
        Bus bus = busRepository.findById(request.getBusId()).orElse(null);
        if (bus == null) {
            return ResponseEntity.status(404).body("❌ Bus not found");
        }

        // 2️⃣ Check seat availability
        if (bus.getAvailableSeats() < request.getSeatsBooked()) {
            return ResponseEntity.badRequest().body("❌ Not enough seats available");
        }

        // 3️⃣ Create booking entity using DTO values
        Booking booking = new Booking();
        booking.setBus(bus);
        booking.setPassengerName(request.getPassengerName());
        booking.setPassengerEmail(request.getPassengerEmail());
        booking.setSeatsBooked(request.getSeatsBooked());
        booking.setStatus(BookingStatus.CONFIRMED);

        // 4️⃣ Update remaining available seats
        bus.setAvailableSeats(bus.getAvailableSeats() - request.getSeatsBooked());
        busRepository.save(bus);

        // 5️⃣ Save booking and return response
        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow();
    }

    

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return ResponseEntity.status(404).body("❌ Booking not found");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return ResponseEntity.badRequest().body("⚠ Booking already cancelled");
        }

        // Restore seats
        Bus bus = booking.getBus();
        bus.setAvailableSeats(bus.getAvailableSeats() + booking.getSeatsBooked());
        busRepository.save(bus);

        // Update booking status
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        return ResponseEntity.ok("✔ Booking cancelled successfully");
    }
}
