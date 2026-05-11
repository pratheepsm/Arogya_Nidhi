package com.arogyanidhi.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ArogyaDao {
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    UserEntity getUserByPhone(String phone);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getUserById(long userId);

    @Insert
    long insertUser(UserEntity user);

    @Query("SELECT * FROM active_session WHERE sessionKey = 'current' LIMIT 1")
    SessionEntity getActiveSession();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertSession(SessionEntity session);

    @Query("DELETE FROM active_session WHERE sessionKey = 'current'")
    void clearSession();

    @Query("SELECT * FROM eligibility_history WHERE userId = :userId ORDER BY checkedAt DESC")
    List<EligibilityHistoryEntity> getEligibilityHistory(long userId);

    @Insert
    void insertEligibilityHistory(EligibilityHistoryEntity history);

    @Query("SELECT * FROM document_progress WHERE userId = :userId")
    List<DocumentProgressEntity> getDocumentProgress(long userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertDocumentProgress(DocumentProgressEntity progress);
}
