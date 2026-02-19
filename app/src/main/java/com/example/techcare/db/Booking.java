package com.example.techcare.db;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "bookings",
        foreignKeys = @ForeignKey(entity = User.class,
                                  parentColumns = "id",
                                  childColumns = "userId",
                                  onDelete = ForeignKey.CASCADE),
        indices = {@Index("userId")})
public class Booking {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String serviceName;
    public String issueDetails;
    public String deviceType;
    public String date;
    public String time;
    public double cost;
    public String status;
    public String serviceMethod;

    public Booking(int userId, String serviceName, String issueDetails, String deviceType, String date, String time, double cost, String status, String serviceMethod) {
        this.userId = userId;
        this.serviceName = serviceName;
        this.issueDetails = issueDetails;
        this.deviceType = deviceType;
        this.date = date;
        this.time = time;
        this.cost = cost;
        this.status = status;
        this.serviceMethod = serviceMethod;
    }

    public String getStatus() {
        return status;
    }
}
