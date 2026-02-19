package com.example.techcare.db;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications",
        foreignKeys = @ForeignKey(entity = User.class,
                                  parentColumns = "id",
                                  childColumns = "userId",
                                  onDelete = ForeignKey.CASCADE),
        indices = {@Index(value = "userId")})
public class Notification {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String message;
    public int userId;
    public boolean isRead;

    public Notification() {}

    public Notification(int userId, String title, String message) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.isRead = false; // By default, a new notification is unread
    }
}