package com.smartfinance;

import android.app.Application;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.smartfinance.notifications.NotificationHelper;
import com.smartfinance.workers.SyncWorker;
import com.smartfinance.utils.ThemePreferences;

public class SmartFinanceApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreferences.applySavedTheme(this);
        NotificationHelper.createChannels(this);
        configureFirestorePersistence();
        SyncWorker.schedulePeriodicSync(this);
    }

    private void configureFirestorePersistence() {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build();
        firestore.setFirestoreSettings(settings);
    }
}
