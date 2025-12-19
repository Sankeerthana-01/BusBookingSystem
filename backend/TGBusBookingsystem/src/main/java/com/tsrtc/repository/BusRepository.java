package com.tsrtc.repository;

import com.tsrtc.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusRepository extends JpaRepository<Bus, Long> {

    // Route-based search (ignore date)
    List<Bus> findByFromCityIgnoreCaseAndToCityIgnoreCase(
            String fromCity,
            String toCity
    );
}
