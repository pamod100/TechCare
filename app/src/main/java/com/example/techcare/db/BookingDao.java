package com.example.techcare.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookingDao {
    @Insert
    long addBooking(Booking booking);

    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY id DESC")
    List<Booking> getUserBookings(int userId);

    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    Booking getBookingById(long bookingId);

    @Update
    void updateBooking(Booking booking);

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    void updateBookingStatus(long bookingId, String status);
}
