package com.smartfinance.workers;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.work.ListenableWorker;
import androidx.work.testing.TestWorkerBuilder;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.Executors;

@RunWith(AndroidJUnit4.class)
public class SyncWorkerIntegrationTest {

    @Test
    public void syncWorkerSucceedsCleanlyWhenSignedOut() {
        Context context = ApplicationProvider.getApplicationContext();
        SyncWorker worker = TestWorkerBuilder.from(
                context,
                SyncWorker.class,
                Executors.newSingleThreadExecutor()
        ).build();

        ListenableWorker.Result result = worker.doWork();
        assertEquals(ListenableWorker.Result.success(), result);
    }
}
