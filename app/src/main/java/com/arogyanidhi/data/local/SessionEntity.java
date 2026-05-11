package com.arogyanidhi.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "active_session")
public class SessionEntity {
    @PrimaryKey
    @NonNull
    public final String sessionKey;
    public final long userId;
    public final long loggedInAt;

    public SessionEntity(@NonNull String sessionKey, long userId, long loggedInAt) {
        this.sessionKey = sessionKey;
        this.userId = userId;
        this.loggedInAt = loggedInAt;
    }
}
