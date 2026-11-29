package com.edu.project.repo.bookingRepo;

import com.edu.project.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepo extends JpaRepository<Booking, Integer> {
    List<Booking> findByAccount_IdOrderByBookingDateDesc(Integer accountId);
    List<Booking> findByAccount_Username(String username);
    List<Booking> findByStatus(String status);
    List<Booking> findByBookingDate(LocalDate bookingDate);
}