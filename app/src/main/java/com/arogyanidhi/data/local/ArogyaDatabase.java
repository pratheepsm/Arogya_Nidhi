package com.arogyanidhi.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                EligibilityHistoryEntity.class,
                DocumentProgressEntity.class,
                UserEntity.class,
                SessionEntity.class
        },
        version = 2,
        exportSchema = false
)
public abstract class ArogyaDatabase extends RoomDatabase {
    private static volatile ArogyaDatabase instance;

    public abstract ArogyaDao arogyaDao();

    public static ArogyaDatabase getDatabase(Context context) {
        if (instance == null) {
            synchronized (ArogyaDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            ArogyaDatabase.class,
                            "arogya_nidhi.db"
                    )
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return instance;
    }
}
