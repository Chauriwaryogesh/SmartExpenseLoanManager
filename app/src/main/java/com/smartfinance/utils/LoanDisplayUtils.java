package com.smartfinance.utils;

import com.smartfinance.constants.AppConstants;

public final class LoanDisplayUtils {
    private LoanDisplayUtils() {}

    public static String loanTypeLabel(String type, String customCategory) {
        if (type == null) return "Loan";
        switch (type) {
            case AppConstants.LOAN_TYPE_CREDIT_CARD: return "Credit Card Loan";
            case AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO: return "Credit Card Jumbo Loan";
            case AppConstants.LOAN_TYPE_INSURANCE_POLICY: return "Insurance Policy Loan";
            case AppConstants.LOAN_TYPE_PERSONAL: return "Personal Loan";
            case AppConstants.LOAN_TYPE_HOME: return "Home Loan";
            case AppConstants.LOAN_TYPE_VEHICLE: return "Vehicle Loan";
            case AppConstants.LOAN_TYPE_CUSTOM:
                return (customCategory != null && !customCategory.trim().isEmpty())
                        ? customCategory.trim() : "Custom Loan";
            default: return type;
        }
    }

    public static String loanTypeFromLabel(String label) {
        if (label == null) return AppConstants.LOAN_TYPE_PERSONAL;
        switch (label) {
            case "Credit Card Loan": return AppConstants.LOAN_TYPE_CREDIT_CARD;
            case "Credit Card Jumbo Loan": return AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO;
            case "Insurance Policy Loan": return AppConstants.LOAN_TYPE_INSURANCE_POLICY;
            case "Personal Loan": return AppConstants.LOAN_TYPE_PERSONAL;
            case "Home Loan": return AppConstants.LOAN_TYPE_HOME;
            case "Vehicle Loan": return AppConstants.LOAN_TYPE_VEHICLE;
            case "Custom Loan": return AppConstants.LOAN_TYPE_CUSTOM;
            default: return AppConstants.LOAN_TYPE_PERSONAL;
        }
    }
}
