package com.tsrtc.service;

import com.tsrtc.model.Bus;
import com.tsrtc.repository.BusRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BusService {

    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public List<Bus> search(String from, String to, LocalDate date) {

        // 1️⃣ Search DB based on route only (ignore date in DB)
        List<Bus> buses = busRepository
                .findByFromCityIgnoreCaseAndToCityIgnoreCase(from, to);

        // 2️⃣ If not found → auto-generate demo buses
        if (buses.isEmpty()) {

            LocalDate travelDate = (date != null) ? date : LocalDate.now().plusDays(1);

            List<Bus> demoList = new ArrayList<>();

            Bus demo1 = new Bus();
            demo1.setName("Express Service");
            demo1.setFromCity(from);
            demo1.setToCity(to);
            demo1.setDepartureTime(LocalTime.of(8, 0));
            demo1.setArrivalTime(LocalTime.of(12, 0));
            demo1.setTravelDate(travelDate);
            demo1.setPrice(500.0);
            demo1.setTotalSeats(40);
            demo1.setAvailableSeats(40);

            Bus demo2 = new Bus();
            demo2.setName("Sleeper Service");
            demo2.setFromCity(from);
            demo2.setToCity(to);
            demo2.setDepartureTime(LocalTime.of(22, 0));
            demo2.setArrivalTime(LocalTime.of(6, 0));
            demo2.setTravelDate(travelDate);
            demo2.setPrice(800.0);
            demo2.setTotalSeats(40);
            demo2.setAvailableSeats(40);

            demoList.add(demo1);
            demoList.add(demo2);

            // Save generated buses so future booking works
            buses = busRepository.saveAll(demoList);
        }

        // 3️⃣ For demo: always show user-selected date in UI
        if (date != null) {
            for (Bus b : buses) {
                b.setTravelDate(date);
            }
        }

        // We don't re-save; this is just what the frontend sees
        return buses;
    }
}
