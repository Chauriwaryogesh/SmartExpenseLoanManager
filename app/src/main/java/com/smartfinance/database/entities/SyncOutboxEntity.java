package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sync_outbox",
        indices = {@Index(value = {"syncStatus", "createdAt"})}
)
public class SyncOutboxEntity {
    @PrimaryKey
    @NonNull
    public String operationId;
    @NonNull
    public String userId;
    @NonNull
    public String entityId;
    @NonNull
    public String entityType;
    @NonNull
    public String operationType;
    public String payloadJson;
    public long createdAt;
    @NonNull
    public String syncStatus;
    public int retryCount;
    public String lastError;

    public SyncOutboxEntity(@NonNull String operationId, @NonNull String userId,
                            @NonNull String entityId, @NonNull String entityType,
                            @NonNull String operationType, String payloadJson,
                            long createdAt, @NonNull String syncStatus,
                            int retryCount, String lastError) {
        this.operationId = operationId;
        this.userId = userId;
        this.entityId = entityId;
        this.entityType = entityType;
        this.operationType = operationType;
        this.payloadJson = payloadJson;
        this.createdAt = createdAt;
        this.syncStatus = syncStatus;
        this.retryCount = retryCount;
        this.lastError = lastError;
    }
}
