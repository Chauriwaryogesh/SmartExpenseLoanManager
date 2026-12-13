package com.smartfinance.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.smartfinance.database.dao.BudgetDao;
import com.smartfinance.database.dao.EmiScheduleDao;
import com.smartfinance.database.dao.ExpenseDao;
import com.smartfinance.database.dao.IncomeDao;
import com.smartfinance.database.dao.LoanDao;
import com.smartfinance.database.dao.LoanDetailsDao;
import com.smartfinance.database.dao.PaymentAuditDao;
import com.smartfinance.database.dao.PaymentDao;
import com.smartfinance.database.dao.ReminderDao;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.dao.UserProfileDao;
import com.smartfinance.database.entities.BudgetEntity;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.database.entities.ExpenseEntity;
import com.smartfinance.database.entities.IncomeEntity;
import com.smartfinance.database.entities.LoanDetailsEntity;
import com.smartfinance.database.entities.LoanEntity;
import com.smartfinance.database.entities.PaymentAuditEntity;
import com.smartfinance.database.entities.PaymentEntity;
import com.smartfinance.database.entities.ReminderEntity;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.database.entities.UserProfileEntity;

@Database(
        entities = {
                UserProfileEntity.class,
                SyncOutboxEntity.class,
                LoanEntity.class,
                LoanDetailsEntity.class,
                EmiScheduleEntity.class,
                PaymentEntity.class,
                PaymentAuditEntity.class,
                ReminderEntity.class,
                IncomeEntity.class,
                ExpenseEntity.class,
                BudgetEntity.class
        },
        version = 5,
        exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "smart_finance_db";
    private static volatile AppDatabase instance;

    public abstract UserProfileDao userProfileDao();
    public abstract SyncOutboxDao syncOutboxDao();
    public abstract LoanDao loanDao();
    public abstract LoanDetailsDao loanDetailsDao();
    public abstract EmiScheduleDao emiScheduleDao();
    public abstract PaymentDao paymentDao();
    public abstract PaymentAuditDao paymentAuditDao();
    public abstract ReminderDao reminderDao();
    public abstract IncomeDao incomeDao();
    public abstract ExpenseDao expenseDao();
    public abstract BudgetDao budgetDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
