package com.smartfinance.constants;

public final class AppConstants {
    private AppConstants() {}

    // Defaults
    public static final String DEFAULT_CURRENCY = "INR";
    public static final String DEFAULT_TIMEZONE = "Asia/Kolkata";
    public static final String DEFAULT_ACCOUNT_STATUS = "ACTIVE";
    public static final String ACCOUNT_STATUS_PENDING_DELETION = "PENDING_DELETION";

    // Firestore Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_LOANS = "loans";
    public static final String COLLECTION_LOAN_DETAILS = "loanDetails";
    public static final String DOC_LOAN_DETAILS = "details";
    public static final String COLLECTION_EMI_SCHEDULE = "emiSchedule";
    public static final String COLLECTION_PAYMENTS = "payments";
    public static final String COLLECTION_AUDIT_EVENTS = "auditEvents";
    public static final String COLLECTION_INCOMES = "incomes";
    public static final String COLLECTION_EXPENSES = "expenses";
    public static final String COLLECTION_BUDGETS = "budgets";
    public static final String COLLECTION_REMINDERS = "reminders";
    public static final String COLLECTION_MONTHLY_REPORTS = "monthlyReports";

    // Loan Types
    public static final String LOAN_TYPE_CREDIT_CARD = "CREDIT_CARD";
    public static final String LOAN_TYPE_CREDIT_CARD_JUMBO = "CREDIT_CARD_JUMBO";
    public static final String LOAN_TYPE_INSURANCE_POLICY = "INSURANCE_POLICY";
    public static final String LOAN_TYPE_PERSONAL = "PERSONAL";
    public static final String LOAN_TYPE_HOME = "HOME";
    public static final String LOAN_TYPE_VEHICLE = "VEHICLE";
    public static final String LOAN_TYPE_CUSTOM = "CUSTOM";

    // Jumbo Loan Modes
    public static final String JUMBO_MODE_CUSTOM = "CUSTOM";
    public static final String JUMBO_MODE_FIXED_EMI = "FIXED_EMI";

    // Interest Calculation Types
    public static final String INTEREST_REDUCING_BALANCE = "REDUCING_BALANCE";
    public static final String INTEREST_FLAT = "FLAT";
    public static final String INTEREST_ZERO = "ZERO_INTEREST";
    public static final String INTEREST_SIMPLE_POLICY = "SIMPLE_POLICY";
    public static final String INTEREST_REVOLVING_CC = "REVOLVING_CREDIT_CARD";

    // Repayment Frequencies
    public static final String FREQ_MONTHLY = "MONTHLY";
    public static final String FREQ_WEEKLY = "WEEKLY";
    public static final String FREQ_QUARTERLY = "QUARTERLY";
    public static final String FREQ_ANNUALLY = "ANNUALLY";
    public static final String FREQ_LUMP_SUM = "LUMP_SUM";
    public static final String FREQ_CUSTOM = "CUSTOM";

    // Policy Loan Repayment Structures
    public static final String POLICY_STRUCT_INTEREST_ONLY = "INTEREST_ONLY";
    public static final String POLICY_STRUCT_PRINCIPAL_PLUS_INTEREST = "PRINCIPAL_PLUS_INTEREST";
    public static final String POLICY_STRUCT_QUARTERLY_INTEREST = "QUARTERLY_INTEREST";
    public static final String POLICY_STRUCT_ANNUAL_INTEREST = "ANNUAL_INTEREST";
    public static final String POLICY_STRUCT_MANUAL = "MANUAL_SCHEDULE";
    public static final String POLICY_STRUCT_LUMP_SUM = "LUMP_SUM_PRINCIPAL";

    // Loan Statuses
    public static final String LOAN_STATUS_ACTIVE = "ACTIVE";
    public static final String LOAN_STATUS_PAID = "PAID";
    public static final String LOAN_STATUS_OVERDUE = "OVERDUE";
    public static final String LOAN_STATUS_CLOSED = "CLOSED";
    public static final String LOAN_STATUS_CANCELLED = "CANCELLED";

    // EMI Statuses
    public static final String EMI_STATUS_UPCOMING = "UPCOMING";
    public static final String EMI_STATUS_DUE_TODAY = "DUE_TODAY";
    public static final String EMI_STATUS_PARTIALLY_PAID = "PARTIALLY_PAID";
    public static final String EMI_STATUS_PAID = "PAID";
    public static final String EMI_STATUS_OVERDUE = "OVERDUE";
    public static final String EMI_STATUS_CANCELLED = "CANCELLED";

    // Payment Statuses
    public static final String PAYMENT_STATUS_RECORDED = "RECORDED";
    public static final String PAYMENT_STATUS_CONFIRMED = "CONFIRMED";
    public static final String PAYMENT_STATUS_REVERSED = "REVERSED";

    // Outbox Sync Statuses
    public static final String SYNC_PENDING = "PENDING";
    public static final String SYNC_IN_PROGRESS = "IN_PROGRESS";
    public static final String SYNC_COMPLETED = "COMPLETED";
    public static final String SYNC_FAILED = "FAILED";

    // Preferences & Intent Extras
    public static final String PREFS_NAME = "smart_finance_prefs";
    public static final String KEY_DARK_MODE = "dark_mode_enabled";
    public static final String EXTRA_IS_INITIAL_SETUP = "extra_is_initial_setup";
    public static final String EXTRA_LOAN_ID = "extra_loan_id";
}
