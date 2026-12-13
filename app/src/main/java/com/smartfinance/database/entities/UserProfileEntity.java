package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smartfinance.models.UserProfile;

@Entity(tableName = "user_profiles")
public class UserProfileEntity {
    @PrimaryKey
    @NonNull
    public String userId;
    public String fullName;
    public String email;
    public String profileImageUrl;
    public String mobileNumber;
    public String currency;
    public String timezone;
    public String accountStatus;
    public long createdAt;
    public long updatedAt;

    public UserProfileEntity(@NonNull String userId, String fullName, String email,
                             String profileImageUrl, String mobileNumber, String currency,
                             String timezone, String accountStatus, long createdAt, long updatedAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.profileImageUrl = profileImageUrl;
        this.mobileNumber = mobileNumber;
        this.currency = currency;
        this.timezone = timezone;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static UserProfileEntity fromModel(UserProfile profile) {
        return new UserProfileEntity(
                profile.getUserId(),
                profile.getFullName(),
                profile.getEmail(),
                profile.getProfileImageUrl(),
                profile.getMobileNumber(),
                profile.getCurrency(),
                profile.getTimezone(),
                profile.getAccountStatus(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    public UserProfile toModel() {
        UserProfile model = new UserProfile(
                userId, fullName, email, profileImageUrl,
                mobileNumber, currency, timezone, createdAt, updatedAt
        );
        model.setAccountStatus(accountStatus);
        return model;
    }
}
