package com.example.MeetingRooms.repository;



import com.example.MeetingRooms.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

public interface BookingRepository
        extends JpaRepository<Booking, Integer> {

    boolean existsByDateAndStartTimeLessThanAndEndTimeGreaterThan(
            LocalDate date,
            LocalTime endTime,
            LocalTime startTime
    );
}

