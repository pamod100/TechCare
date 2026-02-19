package com.example.techcare.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String fullName;
    public String email;
    public String phone;
    public String password;

    public String serviceLocation;
    public String professionalBio;
    public String profileImageUri;

    // A single, public, no-argument constructor for Room. This is a robust pattern.
    public User() {}
}