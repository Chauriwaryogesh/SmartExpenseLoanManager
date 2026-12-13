package com.smartfinance.models;

import com.smartfinance.constants.AppConstants;

public class UserProfile {
    private String userId;
    private String fullName;
    private String email;
    private String profileImageUrl;
    private String mobileNumber;
    private String currency;
    private String timezone;
    private String accountStatus;
    private long createdAt;
    private long updatedAt;

    public UserProfile() {
        // Required empty constructor for Firestore deserialization
    }

    public UserProfile(String userId, String fullName, String email, String profileImageUrl,
                       String mobileNumber, String currency, String timezone,
                       long createdAt, long updatedAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.profileImageUrl = profileImageUrl;
        this.mobileNumber = mobileNumber;
        this.currency = (currency != null && !currency.isEmpty()) ? currency : AppConstants.DEFAULT_CURRENCY;
        this.timezone = (timezone != null && !timezone.isEmpty()) ? timezone : AppConstants.DEFAULT_TIMEZONE;
        this.accountStatus = AppConstants.DEFAULT_ACCOUNT_STATUS;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
