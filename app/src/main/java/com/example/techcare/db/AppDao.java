package com.example.techcare.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AppDao {
    @Insert
    void registerUser(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :pass LIMIT 1")
    User loginUser(String email, String pass);

    @Query("SELECT * FROM users WHERE id = :uid")
    User getUserById(int uid);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    User findByPhone(String phone);

    @Query("SELECT * FROM users WHERE email = :email AND phone = :phone LIMIT 1")
    User findByEmailAndPhone(String email, String phone);

    @Update
    void updateUser(User user);

    @Insert
    void addBooking(Booking booking);

    @Query("SELECT * FROM bookings WHERE userId = :uid ORDER BY id DESC")
    List<Booking> getUserBookings(int uid);

    @Update
    void updateBooking(Booking booking);

    @Insert
    void addNotification(Notification notification);

    @Query("SELECT * FROM notifications WHERE userId = :uid ORDER BY id DESC")
    List<Notification> getUserNotifications(int uid);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :uid AND isRead = 0")
    int getUnreadNotificationCount(int uid);

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :uid")
    void markAllNotificationsAsRead(int uid);
}