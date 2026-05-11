package com.arogyanidhi.data.local;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "users",
        indices = {
                @Index(value = {"phone"}, unique = true)
        }
)
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    public final long id;
    public final String fullName;
    public final String phone;
    public final String email;
    public final String district;
    public final String passwordHash;
    public final long createdAt;

    public UserEntity(
            long id,
            String fullName,
            String phone,
            String email,
            String district,
            String passwordHash,
            long createdAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.district = district;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }
}
