package com.example.MeetingRooms.service;

import com.example.MeetingRooms.repository.BookingRepository;
import com.example.MeetingRooms.model.Booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public synchronized Booking bookMeetingRoom(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        if (date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Date, start time and end time are required."
            );
        }

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Past dates are not allowed."
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time."
            );
        }

        long duration = Duration.between(
                startTime, endTime
        ).toMinutes();

        if (duration != 60) {
            throw new IllegalArgumentException(
                    "Only 1-hour booking slots are allowed."
            );
        }

        if (isOverlapping(date, startTime, endTime)) {
            throw new IllegalArgumentException(
                    "Meeting room is already booked for this time slot."
            );
        }

        Booking booking = new Booking(
                0,
                date,
                startTime,
                endTime
        );

        return bookingRepository.save(booking);
    }

    private boolean isOverlapping(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        return bookingRepository
                .existsByDateAndStartTimeLessThanAndEndTimeGreaterThan(
                        date,
                        endTime,
                        startTime
                );
    }

    public List<Booking> getAllBookings() {

        return bookingRepository.findAll(
                Sort.by("date").ascending()
                        .and(Sort.by("startTime").ascending())
        );
    }

    @Transactional
    public boolean cancelBooking(int bookingId) {

        if (!bookingRepository.existsById(bookingId)) {
            return false;
        }

        bookingRepository.deleteById(bookingId);

        return true;
    }
}

