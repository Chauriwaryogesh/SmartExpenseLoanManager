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

public class AuthViewModel extends AndroidViewModel {
    private final UserRepository userRepository;
    private final MutableLiveData<Resource<UserProfile>> signInState = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.userRepository = new UserRepository(application);
    }

    public boolean isSignedIn() {
        return userRepository.isSignedIn();
    }

    public LiveData<Resource<UserProfile>> getSignInState() {
        return signInState;
    }

    public void signInWithGoogle(@NonNull Activity activity) {
        userRepository.signInWithGoogle(activity, signInState);
    }
}
