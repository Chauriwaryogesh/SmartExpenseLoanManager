package com.smartfinance.repositories;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.dao.UserProfileDao;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.database.entities.UserProfileEntity;
import com.smartfinance.firebase.FirebaseAuthManager;
import com.smartfinance.firebase.FirestoreManager;
import com.smartfinance.models.UserProfile;
import com.smartfinance.utils.AppExecutors;
import com.smartfinance.utils.Resource;

import java.util.UUID;

public class UserRepository {
    private final Context appContext;
    private final FirebaseAuthManager authManager;
    private final FirestoreManager firestoreManager;
    private final UserProfileDao userProfileDao;
    private final SyncOutboxDao syncOutboxDao;
    private final AppExecutors executors;
    private final Gson gson = new Gson();

    public UserRepository(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.authManager = new FirebaseAuthManager();
        this.firestoreManager = new FirestoreManager();
        AppDatabase db = AppDatabase.getInstance(appContext);
        this.userProfileDao = db.userProfileDao();
        this.syncOutboxDao = db.syncOutboxDao();
        this.executors = AppExecutors.getInstance();
    }

    public boolean isSignedIn() {
        return authManager.isSignedIn();
    }

    public FirebaseUser getCurrentFirebaseUser() {
        return authManager.getCurrentUser();
    }

    public LiveData<UserProfile> observeCurrentUserProfile() {
        FirebaseUser user = authManager.getCurrentUser();
        if (user == null) {
            return new MutableLiveData<>(null);
        }
        return Transformations.map(userProfileDao.observeById(user.getUid()),
                entity -> entity != null ? entity.toModel() : null);
    }

    public LiveData<Integer> observePendingSyncCount() {
        return syncOutboxDao.observePendingCount();
    }

    public void signInWithGoogle(@NonNull Activity activity,
                                 @NonNull MutableLiveData<Resource<UserProfile>> resultLiveData) {
        resultLiveData.postValue(Resource.loading(null));
        authManager.signInWithGoogle(activity, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(@NonNull FirebaseUser firebaseUser) {
                syncOrCreateProfile(firebaseUser, resultLiveData);
            }

            @Override
            public void onError(@NonNull String errorMessage) {
                resultLiveData.postValue(Resource.error(errorMessage, null));
            }
        });
    }

    private void syncOrCreateProfile(@NonNull FirebaseUser firebaseUser,
                                     @NonNull MutableLiveData<Resource<UserProfile>> resultLiveData) {
        String uid = firebaseUser.getUid();
        firestoreManager.fetchUserProfile(uid)
                .addOnSuccessListener(snapshot -> {
                    long now = System.currentTimeMillis();
                    UserProfile profile;
                    if (snapshot.exists() && snapshot.toObject(UserProfile.class) != null) {
                        profile = snapshot.toObject(UserProfile.class);
                        profile.setUpdatedAt(now);
                        if (profile.getCurrency() == null || profile.getCurrency().isEmpty()) {
                            profile.setCurrency(AppConstants.DEFAULT_CURRENCY);
                        }
                        if (profile.getTimezone() == null || profile.getTimezone().isEmpty()) {
                            profile.setTimezone(AppConstants.DEFAULT_TIMEZONE);
                        }
                    } else {
                        String photoUrl = firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : "";
                        profile = new UserProfile(
                                uid,
                                firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "",
                                firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "",
                                photoUrl,
                                firebaseUser.getPhoneNumber() != null ? firebaseUser.getPhoneNumber() : "",
                                AppConstants.DEFAULT_CURRENCY,
                                AppConstants.DEFAULT_TIMEZONE,
                                now,
                                now
                        );
                    }
                    persistProfile(profile, resultLiveData);
                })
                .addOnFailureListener(e -> {
                    long now = System.currentTimeMillis();
                    String photoUrl = firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : "";
                    UserProfile fallback = new UserProfile(
                            uid,
                            firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "",
                            firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "",
                            photoUrl,
                            "",
                            AppConstants.DEFAULT_CURRENCY,
                            AppConstants.DEFAULT_TIMEZONE,
                            now,
                            now
                    );
                    persistProfile(fallback, resultLiveData);
                });
    }

    public void updateUserProfile(@NonNull UserProfile profile,
                                  @NonNull MutableLiveData<Resource<UserProfile>> resultLiveData) {
        resultLiveData.postValue(Resource.loading(profile));
        profile.setUpdatedAt(System.currentTimeMillis());
        persistProfile(profile, resultLiveData);
    }

    private void persistProfile(@NonNull UserProfile profile,
                                @NonNull MutableLiveData<Resource<UserProfile>> resultLiveData) {
        executors.diskIO().execute(() -> {
            userProfileDao.upsert(UserProfileEntity.fromModel(profile));
            firestoreManager.saveUserProfile(profile)
                    .addOnSuccessListener(unused -> resultLiveData.postValue(Resource.success(profile)))
                    .addOnFailureListener(e -> {
                        // Queue in Room Outbox for offline sync retry
                        enqueueOutbox(profile.getUserId(), profile.getUserId(), "USER_PROFILE", "UPSERT", gson.toJson(profile));
                        resultLiveData.postValue(Resource.success(profile));
                    });
        });
    }

    private void enqueueOutbox(String userId, String entityId, String entityType, String opType, String payloadJson) {
        executors.diskIO().execute(() -> syncOutboxDao.insert(new SyncOutboxEntity(
                UUID.randomUUID().toString(),
                userId,
                entityId,
                entityType,
                opType,
                payloadJson,
                System.currentTimeMillis(),
                AppConstants.SYNC_PENDING,
                0,
                null
        )));
    }

    public void signOut(@NonNull MutableLiveData<Resource<Boolean>> resultLiveData) {
        resultLiveData.postValue(Resource.loading(null));
        authManager.signOut(appContext, new FirebaseAuthManager.SimpleCallback() {
            @Override
            public void onSuccess() {
                executors.diskIO().execute(() -> {
                    userProfileDao.clearAll();
                    resultLiveData.postValue(Resource.success(true));
                });
            }

            @Override
            public void onError(@NonNull String errorMessage) {
                resultLiveData.postValue(Resource.error(errorMessage, false));
            }
        });
    }

    public void reauthenticateAndDeleteAccount(@NonNull Activity activity,
                                               @NonNull MutableLiveData<Resource<Boolean>> resultLiveData) {
        FirebaseUser currentUser = authManager.getCurrentUser();
        if (currentUser == null) {
            resultLiveData.postValue(Resource.error("No authenticated user found.", false));
            return;
        }
        String uid = currentUser.getUid();
        resultLiveData.postValue(Resource.loading(null));
        authManager.reauthenticateWithGoogle(activity, new FirebaseAuthManager.SimpleCallback() {
            @Override
            public void onSuccess() {
                firestoreManager.deleteAllUserData(uid)
                        .addOnSuccessListener(unused -> authManager.deleteAuthAccount(new FirebaseAuthManager.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                executors.diskIO().execute(() -> {
                                    userProfileDao.deleteById(uid);
                                    syncOutboxDao.clearForUser(uid);
                                    resultLiveData.postValue(Resource.success(true));
                                });
                            }

                            @Override
                            public void onError(@NonNull String errorMessage) {
                                resultLiveData.postValue(Resource.error(errorMessage, false));
                            }
                        }))
                        .addOnFailureListener(e -> resultLiveData.postValue(
                                Resource.error(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Failed to delete Firestore data.", false)
                        ));
            }

            @Override
            public void onError(@NonNull String errorMessage) {
                resultLiveData.postValue(Resource.error("Reauthentication required: " + errorMessage, false));
            }
        });
    }
}
