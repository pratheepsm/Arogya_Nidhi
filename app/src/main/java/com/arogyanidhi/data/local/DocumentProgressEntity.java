package com.arogyanidhi.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(
        tableName = "document_progress",
        primaryKeys = {"userId", "schemeId", "documentName"}
)
public class DocumentProgressEntity {
    public final long userId;
    @NonNull
    public final String schemeId;
    @NonNull
    public final String documentName;
    public final boolean isChecked;
    public final long updatedAt;

    public DocumentProgressEntity(
            long userId,
            @NonNull String schemeId,
            @NonNull String documentName,
            boolean isChecked,
            long updatedAt
    ) {
        this.userId = userId;
        this.schemeId = schemeId;
        this.documentName = documentName;
        this.isChecked = isChecked;
        this.updatedAt = updatedAt;
    }
}
