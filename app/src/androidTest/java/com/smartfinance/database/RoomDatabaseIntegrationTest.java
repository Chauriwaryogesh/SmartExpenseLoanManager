package com.smartfinance.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.database.entities.LoanEntity;
import com.smartfinance.database.entities.PaymentEntity;
import com.smartfinance.database.entities.SyncOutboxEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class RoomDatabaseIntegrationTest {

    private AppDatabase db;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void loanEmiPaymentAndOutboxPersistCorrectly() {
        String userId = "test-user-1";
        String loanId = "loan-101";

        LoanEntity loan = new LoanEntity(loanId, userId);
        loan.loanName = "Home Loan";
        loan.loanType = AppConstants.LOAN_TYPE_HOME;
        loan.principalAmountPaise = 500000000L;
        loan.outstandingPrincipalPaise = 500000000L;
        loan.loanStatus = AppConstants.LOAN_STATUS_ACTIVE;
        loan.createdAt = System.currentTimeMillis();
        loan.updatedAt = loan.createdAt;
        db.loanDao().upsert(loan);

        LoanEntity loadedLoan = db.loanDao().getLoanByIdSync(loanId);
        assertNotNull(loadedLoan);
        assertEquals("Home Loan", loadedLoan.loanName);
        assertEquals(500000000L, loadedLoan.outstandingPrincipalPaise);

        EmiScheduleEntity emi = new EmiScheduleEntity("emi-1", loanId, userId);
        emi.installmentNumber = 1;
        emi.dueDate = System.currentTimeMillis();
        emi.totalDuePaise = 4500000L;
        emi.remainingAmountPaise = 4500000L;
        emi.status = AppConstants.EMI_STATUS_UPCOMING;
        db.emiScheduleDao().upsert(emi);

        PaymentEntity payment = new PaymentEntity("pay-1", "idem-key-001", userId, loanId);
        payment.emiId = "emi-1";
        payment.paymentAmountPaise = 4500000L;
        payment.paymentStatus = AppConstants.PAYMENT_STATUS_RECORDED;
        payment.userRecorded = true;
        payment.createdAt = System.currentTimeMillis();
        db.paymentDao().upsert(payment);

        PaymentEntity byKey = db.paymentDao().getByIdempotencyKeySync("idem-key-001");
        assertNotNull(byKey);
        assertEquals("pay-1", byKey.paymentId);
        assertEquals(4500000L, byKey.paymentAmountPaise);

        SyncOutboxEntity outbox = new SyncOutboxEntity(
                "op-1", userId, loanId, "LOAN", "UPSERT",
                "{}", System.currentTimeMillis(), AppConstants.SYNC_PENDING, 0, null);
        db.syncOutboxDao().insert(outbox);

        List<SyncOutboxEntity> pending = db.syncOutboxDao().getPendingOperationsSync();
        assertEquals(1, pending.size());
        assertEquals("op-1", pending.get(0).operationId);

        db.syncOutboxDao().updateStatus("op-1", AppConstants.SYNC_COMPLETED, 0, null);
        assertEquals(0, db.syncOutboxDao().getPendingOperationsSync().size());
    }
}
