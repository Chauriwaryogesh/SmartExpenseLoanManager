package com.smartfinance.viewmodels;

import android.app.Activity;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.smartfinance.models.UserProfile;
import com.smartfinance.repositories.UserRepository;
import com.smartfinance.utils.Resource;

public class ProfileViewModel extends AndroidViewModel {
    private final UserRepository userRepository;
    private final MutableLiveData<Resource<UserProfile>> saveProfileState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> logoutState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> deleteAccountState = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        this.userRepository = new UserRepository(application);
    }

    public LiveData<UserProfile> observeProfile() {
        return userRepository.observeCurrentUserProfile();
    }

    public LiveData<Integer> observePendingSyncCount() {
        return userRepository.observePendingSyncCount();
    }

    public LiveData<Resource<UserProfile>> getSaveProfileState() {
        return saveProfileState;
    }

    public LiveData<Resource<Boolean>> getLogoutState() {
        return logoutState;
    }

    public LiveData<Resource<Boolean>> getDeleteAccountState() {
        return deleteAccountState;
    }

    public void saveProfile(@NonNull UserProfile profile) {
        userRepository.updateUserProfile(profile, saveProfileState);
    }

    public void signOut() {
        userRepository.signOut(logoutState);
    }

    public void deleteAccount(@NonNull Activity activity) {
        userRepository.reauthenticateAndDeleteAccount(activity, deleteAccountState);
    }
}
