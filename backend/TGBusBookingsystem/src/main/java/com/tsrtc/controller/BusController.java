package com.tsrtc.controller;

import com.tsrtc.model.Bus;
import com.tsrtc.repository.BusRepository;
import com.tsrtc.service.BusService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/buses")
@CrossOrigin(origins = "http://localhost:5173") // React (Vite) frontend
public class BusController {

    private final BusRepository busRepository;
    private final BusService busService;

    public BusController(BusRepository busRepository, BusService busService) {
        this.busRepository = busRepository;
        this.busService = busService;
    }

    // ---------- Add a new bus (for admin / testing) ----------
    @PostMapping
    public ResponseEntity<Bus> addBus(@RequestBody Bus bus) {
        if (bus.getAvailableSeats() == null) {
            bus.setAvailableSeats(bus.getTotalSeats());
        }
        Bus saved = busRepository.save(bus);
        return ResponseEntity.ok(saved);
    }

    // ---------- Search buses (any route, any date) ----------
    @GetMapping
    public ResponseEntity<List<Bus>> getBuses(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        // Delegate to service: will search by route, generate demo buses if needed,
        // and override travelDate with the selected date for UI.
        List<Bus> buses = busService.search(from, to, date);
        return ResponseEntity.ok(buses);
    }

    // ---------- Get single bus by id ----------
    @GetMapping("/{id}")
    public ResponseEntity<Bus> getBus(@PathVariable Long id) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found with id: " + id));
        return ResponseEntity.ok(bus);
    }
}
