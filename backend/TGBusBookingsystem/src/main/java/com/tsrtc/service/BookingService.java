package com.tsrtc.service;

import com.tsrtc.dto.BookingRequest;
import com.tsrtc.model.Booking;
import com.tsrtc.model.BookingStatus;
import com.tsrtc.model.Bus;
import com.tsrtc.exception.BadRequestException;
import com.tsrtc.exception.ResourceNotFoundException;
import com.tsrtc.repository.BookingRepository;
import com.tsrtc.repository.BusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BusRepository busRepository;

    public BookingService(BookingRepository bookingRepository, BusRepository busRepository) {
        this.bookingRepository = bookingRepository;
        this.busRepository = busRepository;
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {

        Bus bus = busRepository.findById(request.getBusId())
                .orElseThrow(() -> new ResourceNotFoundException("Bus not found with id: " + request.getBusId()));

        if (bus.getAvailableSeats() < request.getSeatsBooked()) {
            throw new BadRequestException("Not enough seats available");
        }

        Booking booking = new Booking();
        booking.setBus(bus);
        booking.setPassengerName(request.getPassengerName());
        booking.setPassengerEmail(request.getPassengerEmail());
        booking.setSeatsBooked(request.getSeatsBooked());
        booking.setStatus(BookingStatus.CONFIRMED);

        bus.setAvailableSeats(bus.getAvailableSeats() - request.getSeatsBooked());
        busRepository.save(bus);

        return bookingRepository.save(booking);
    }

    public Booking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }

        Bus bus = booking.getBus();
        bus.setAvailableSeats(bus.getAvailableSeats() + booking.getSeatsBooked());
        busRepository.save(bus);

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
}
