package com.smartfinance.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.R;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityAddEditLoanBinding;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.LoanDisplayUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.LoanViewModel;

import java.math.BigDecimal;
import java.util.Calendar;

public class AddEditLoanActivity extends AppCompatActivity {

    private static final String[] LOAN_TYPE_LABELS = {
            "Credit Card Loan",
            "Credit Card Jumbo Loan",
            "Insurance Policy Loan",
            "Personal Loan",
            "Home Loan",
            "Vehicle Loan",
            "Custom Loan"
    };

    private static final String[] INTEREST_CALC_TYPES = {
            AppConstants.INTEREST_REDUCING_BALANCE,
            AppConstants.INTEREST_FLAT,
            AppConstants.INTEREST_ZERO,
            AppConstants.INTEREST_SIMPLE_POLICY,
            AppConstants.INTEREST_REVOLVING_CC
    };

    private static final String[] REPAYMENT_FREQUENCIES = {
            AppConstants.FREQ_MONTHLY,
            AppConstants.FREQ_WEEKLY,
            AppConstants.FREQ_QUARTERLY,
            AppConstants.FREQ_ANNUALLY,
            AppConstants.FREQ_LUMP_SUM,
            AppConstants.FREQ_CUSTOM
    };

    private static final String[] POLICY_STRUCTURES = {
            AppConstants.POLICY_STRUCT_INTEREST_ONLY,
            AppConstants.POLICY_STRUCT_PRINCIPAL_PLUS_INTEREST,
            AppConstants.POLICY_STRUCT_QUARTERLY_INTEREST,
            AppConstants.POLICY_STRUCT_ANNUAL_INTEREST,
            AppConstants.POLICY_STRUCT_MANUAL,
            AppConstants.POLICY_STRUCT_LUMP_SUM
    };

    private ActivityAddEditLoanBinding binding;
    private LoanViewModel loanViewModel;
    private String editingLoanId;
    private Loan existingLoan;
    private LoanDetails existingDetails;

    private long disbursementDateMillis = System.currentTimeMillis();
    private long firstDueDateMillis = System.currentTimeMillis() + (30L * 24L * 60L * 60L * 1000L);
    private String selectedLoanType = AppConstants.LOAN_TYPE_PERSONAL;
    private String selectedJumboMode = AppConstants.JUMBO_MODE_CUSTOM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditLoanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loanViewModel = new ViewModelProvider(this).get(LoanViewModel.class);
        editingLoanId = getIntent().getStringExtra(AppConstants.EXTRA_LOAN_ID);

        setupToolbar();
        setupDropdownsAndToggles();
        setupDatePickers();
        observeViewModel();

        binding.btnSaveLoan.setOnClickListener(v -> validateAndSave());

        if (editingLoanId != null && !editingLoanId.isEmpty()) {
            binding.toolbarAddEditLoan.setTitle("Edit Loan");
            binding.btnSaveLoan.setText("Update Loan");
            loadExistingLoan(editingLoanId);
        } else {
            updateDateFields();
            updateDynamicSections();
        }
    }

    private void setupToolbar() {
        binding.toolbarAddEditLoan.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarAddEditLoan.setNavigationOnClickListener(v -> finish());
    }

    private void setupDropdownsAndToggles() {
        binding.actvLoanType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, LOAN_TYPE_LABELS));
        binding.actvLoanType.setText("Personal Loan", false);
        binding.actvLoanType.setOnItemClickListener((parent, view, position, id) -> {
            selectedLoanType = LoanDisplayUtils.loanTypeFromLabel(LOAN_TYPE_LABELS[position]);
            updateDynamicSections();
        });

        binding.actvInterestCalcType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, INTEREST_CALC_TYPES));
        binding.actvInterestCalcType.setText(AppConstants.INTEREST_REDUCING_BALANCE, false);

        binding.actvRepaymentFrequency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, REPAYMENT_FREQUENCIES));
        binding.actvRepaymentFrequency.setText(AppConstants.FREQ_MONTHLY, false);

        binding.actvPolicyStructure.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, POLICY_STRUCTURES));
        binding.actvPolicyStructure.setText(AppConstants.POLICY_STRUCT_INTEREST_ONLY, false);

        binding.actvPolicyInterestFreq.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, REPAYMENT_FREQUENCIES));
        binding.actvPolicyInterestFreq.setText(AppConstants.FREQ_QUARTERLY, false);

        binding.actvPolicyPrincipalFreq.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, REPAYMENT_FREQUENCIES));
        binding.actvPolicyPrincipalFreq.setText(AppConstants.FREQ_LUMP_SUM, false);

        binding.toggleJumboMode.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnJumboFixedMode) {
                selectedJumboMode = AppConstants.JUMBO_MODE_FIXED_EMI;
                binding.layoutJumboCustom.setVisibility(View.GONE);
                binding.layoutJumboFixed.setVisibility(View.VISIBLE);
            } else {
                selectedJumboMode = AppConstants.JUMBO_MODE_CUSTOM;
                binding.layoutJumboCustom.setVisibility(View.VISIBLE);
                binding.layoutJumboFixed.setVisibility(View.GONE);
            }
        });
    }

    private void updateDynamicSections() {
        binding.tilCustomCategory.setVisibility(AppConstants.LOAN_TYPE_CUSTOM.equals(selectedLoanType) ? View.VISIBLE : View.GONE);
        binding.sectionCreditCard.setVisibility(AppConstants.LOAN_TYPE_CREDIT_CARD.equals(selectedLoanType) ? View.VISIBLE : View.GONE);
        binding.sectionJumbo.setVisibility(AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO.equals(selectedLoanType) ? View.VISIBLE : View.GONE);
        binding.sectionPolicyLoan.setVisibility(AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(selectedLoanType) ? View.VISIBLE : View.GONE);

        if (AppConstants.LOAN_TYPE_CREDIT_CARD.equals(selectedLoanType)) {
            binding.actvInterestCalcType.setText(AppConstants.INTEREST_REVOLVING_CC, false);
        } else if (AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(selectedLoanType)) {
            binding.actvInterestCalcType.setText(AppConstants.INTEREST_SIMPLE_POLICY, false);
            binding.actvRepaymentFrequency.setText(AppConstants.FREQ_QUARTERLY, false);
        }
    }

    private void setupDatePickers() {
        binding.etDisbursementDate.setOnClickListener(v -> showDatePicker(disbursementDateMillis, millis -> {
            disbursementDateMillis = millis;
            updateDateFields();
        }));
        binding.etFirstDueDate.setOnClickListener(v -> showDatePicker(firstDueDateMillis, millis -> {
            firstDueDateMillis = millis;
            updateDateFields();
        }));
    }

    private interface DateCallback {
        void onDateSelected(long millis);
    }

    private void showDatePicker(long initialMillis, DateCallback callback) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(initialMillis);
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 9, 0, 0);
            chosen.set(Calendar.MILLISECOND, 0);
            callback.onDateSelected(chosen.getTimeInMillis());
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateFields() {
        binding.etDisbursementDate.setText(DateUtils.formatEpochMillis(disbursementDateMillis, AppConstants.DEFAULT_TIMEZONE));
        binding.etFirstDueDate.setText(DateUtils.formatEpochMillis(firstDueDateMillis, AppConstants.DEFAULT_TIMEZONE));
    }

    private void loadExistingLoan(String loanId) {
        loanViewModel.observeLoanById(loanId).observe(this, loan -> {
            if (loan == null || existingLoan != null) return;
            existingLoan = loan;
            selectedLoanType = loan.getLoanType();
            binding.actvLoanType.setText(LoanDisplayUtils.loanTypeLabel(loan.getLoanType(), null), false);
            binding.etCustomCategory.setText(loan.getCustomCategoryName());
            binding.etLoanName.setText(loan.getLoanName());
            binding.etLenderName.setText(loan.getLenderName());
            binding.etAccountRef.setText(loan.getAccountReference());
            binding.etPrincipal.setText(CurrencyUtils.paiseToRupees(loan.getPrincipalAmountPaise()).toPlainString());
            binding.etDisbursed.setText(CurrencyUtils.paiseToRupees(loan.getDisbursedAmountPaise()).toPlainString());
            binding.etInterestRate.setText(loan.getInterestRate());
            binding.etTenure.setText(String.valueOf(loan.getTenure()));
            if (loan.getEmiAmountPaise() > 0) {
                binding.etEmiAmount.setText(CurrencyUtils.paiseToRupees(loan.getEmiAmountPaise()).toPlainString());
            }
            binding.actvInterestCalcType.setText(loan.getInterestCalculationType(), false);
            binding.actvRepaymentFrequency.setText(loan.getRepaymentFrequency(), false);
            binding.etNotes.setText(loan.getNotes());
            if (loan.getDisbursementDate() > 0) disbursementDateMillis = loan.getDisbursementDate();
            if (loan.getFirstDueDate() > 0) firstDueDateMillis = loan.getFirstDueDate();
            updateDateFields();
            updateDynamicSections();
        });

        loanViewModel.observeLoanDetails(loanId).observe(this, details -> {
            if (details == null || existingDetails != null) return;
            existingDetails = details;
            binding.etCcCardName.setText(details.getCardName());
            binding.etCcHolderName.setText(details.getCardHolderName());
            binding.etCcLastFour.setText(details.getLastFourDigits());
            if (details.getCreditLimitPaise() > 0) binding.etCcCreditLimit.setText(CurrencyUtils.paiseToRupees(details.getCreditLimitPaise()).toPlainString());
            if (details.getLatePaymentChargesPaise() > 0) binding.etCcLateCharges.setText(CurrencyUtils.paiseToRupees(details.getLatePaymentChargesPaise()).toPlainString());
            if (details.getTotalAmountDuePaise() > 0) binding.etCcTotalDue.setText(CurrencyUtils.paiseToRupees(details.getTotalAmountDuePaise()).toPlainString());
            if (details.getMinimumAmountDuePaise() > 0) binding.etCcMinDue.setText(CurrencyUtils.paiseToRupees(details.getMinimumAmountDuePaise()).toPlainString());
            if (details.getStatementDateDay() > 0) binding.etCcStatementDay.setText(String.valueOf(details.getStatementDateDay()));
            if (details.getPaymentDueDateDay() > 0) binding.etCcDueDay.setText(String.valueOf(details.getPaymentDueDateDay()));
            binding.etCcBillingCycle.setText(details.getBillingCycle());

            if (AppConstants.JUMBO_MODE_FIXED_EMI.equals(details.getJumboMode())) {
                binding.toggleJumboMode.check(R.id.btnJumboFixedMode);
            } else {
                binding.toggleJumboMode.check(R.id.btnJumboCustomMode);
            }
            if (details.getProcessingFeesPaise() > 0) binding.etJumboProcessingFees.setText(CurrencyUtils.paiseToRupees(details.getProcessingFeesPaise()).toPlainString());
            if (details.getOtherChargesPaise() > 0) binding.etJumboOtherCharges.setText(CurrencyUtils.paiseToRupees(details.getOtherChargesPaise()).toPlainString());
            if (details.getTotalRepaymentAmountPaise() > 0) binding.etJumboTotalRepayment.setText(CurrencyUtils.paiseToRupees(details.getTotalRepaymentAmountPaise()).toPlainString());

            binding.etPolicyName.setText(details.getPolicyName());
            binding.etPolicyNumber.setText(details.getPolicyNumber());
            binding.etPolicyHolder.setText(details.getPolicyHolder());
            if (details.getPolicyRepaymentStructure() != null) binding.actvPolicyStructure.setText(details.getPolicyRepaymentStructure(), false);
            if (details.getInterestPaymentFrequency() != null) binding.actvPolicyInterestFreq.setText(details.getInterestPaymentFrequency(), false);
            if (details.getPrincipalRepaymentFrequency() != null) binding.actvPolicyPrincipalFreq.setText(details.getPrincipalRepaymentFrequency(), false);
        });
    }

    private void observeViewModel() {
        loanViewModel.getSaveLoanState().observe(this, res -> {
            if (res == null) return;
            boolean loading = res.getStatus() == Resource.Status.LOADING;
            binding.progressSaveLoan.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSaveLoan.setEnabled(!loading);
            if (res.getStatus() == Resource.Status.SUCCESS) {
                finish();
            } else if (res.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        res.getMessage() != null ? res.getMessage() : "Error saving loan.",
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void validateAndSave() {
        String loanName = textOf(binding.etLoanName);
        String lender = textOf(binding.etLenderName);
        if (loanName.isEmpty()) {
            binding.tilLoanName.setError("Loan name is required");
            return;
        }
        binding.tilLoanName.setError(null);
        if (lender.isEmpty()) {
            binding.tilLenderName.setError("Lender name is required");
            return;
        }
        binding.tilLenderName.setError(null);

        long principalPaise = parsePaise(textOf(binding.etPrincipal));
        if (principalPaise <= 0L) {
            binding.tilPrincipal.setError("Enter a valid principal amount");
            return;
        }
        binding.tilPrincipal.setError(null);

        if (AppConstants.LOAN_TYPE_CREDIT_CARD.equals(selectedLoanType)) {
            String last4 = textOf(binding.etCcLastFour);
            if (!last4.isEmpty() && last4.length() != 4) {
                binding.tilCcLastFour.setError("Enter exactly 4 digits");
                return;
            }
            binding.tilCcLastFour.setError(null);
        }

        Loan loan = existingLoan != null ? existingLoan : new Loan();
        loan.setLoanName(loanName);
        loan.setLoanType(selectedLoanType);
        loan.setCustomCategoryName(textOf(binding.etCustomCategory));
        loan.setLenderName(lender);
        loan.setAccountReference(textOf(binding.etAccountRef));
        loan.setPrincipalAmountPaise(principalPaise);

        long disbursedPaise = parsePaise(textOf(binding.etDisbursed));
        loan.setDisbursedAmountPaise(disbursedPaise > 0 ? disbursedPaise : principalPaise);
        loan.setDisbursementDate(disbursementDateMillis);
        loan.setStartDate(disbursementDateMillis);
        loan.setFirstDueDate(firstDueDateMillis);
        if (loan.getNextDueDate() <= 0) {
            loan.setNextDueDate(firstDueDateMillis);
        }

        String rate = textOf(binding.etInterestRate);
        loan.setInterestRate(rate.isEmpty() ? "0" : rate);
        loan.setInterestCalculationType(binding.actvInterestCalcType.getText().toString().trim());
        loan.setRepaymentFrequency(binding.actvRepaymentFrequency.getText().toString().trim());
        int tenure = parseIntSafe(textOf(binding.etTenure));
        loan.setTenure(tenure);
        long emiPaise = parsePaise(textOf(binding.etEmiAmount));
        loan.setEmiAmountPaise(emiPaise);

        if (existingLoan == null) {
            loan.setOutstandingPrincipalPaise(principalPaise);
            loan.setLoanStatus(AppConstants.LOAN_STATUS_ACTIVE);
        }
        loan.setNotes(textOf(binding.etNotes));

        LoanDetails details = buildSpecializedDetails(loan, emiPaise, tenure);
        loanViewModel.saveLoan(loan, details);
    }

    private LoanDetails buildSpecializedDetails(Loan loan, long emiPaise, int tenure) {
        if (!AppConstants.LOAN_TYPE_CREDIT_CARD.equals(selectedLoanType)
                && !AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO.equals(selectedLoanType)
                && !AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(selectedLoanType)) {
            return null;
        }
        LoanDetails d = existingDetails != null ? existingDetails : new LoanDetails();
        if (AppConstants.LOAN_TYPE_CREDIT_CARD.equals(selectedLoanType)) {
            d.setBankName(loan.getLenderName());
            d.setCardName(textOf(binding.etCcCardName));
            d.setCardHolderName(textOf(binding.etCcHolderName));
            d.setLastFourDigits(textOf(binding.etCcLastFour));
            d.setCreditLimitPaise(parsePaise(textOf(binding.etCcCreditLimit)));
            d.setLatePaymentChargesPaise(parsePaise(textOf(binding.etCcLateCharges)));
            d.setTotalAmountDuePaise(parsePaise(textOf(binding.etCcTotalDue)));
            d.setMinimumAmountDuePaise(parsePaise(textOf(binding.etCcMinDue)));
            d.setStatementDateDay(parseIntSafe(textOf(binding.etCcStatementDay)));
            d.setPaymentDueDateDay(parseIntSafe(textOf(binding.etCcDueDay)));
            d.setBillingCycle(textOf(binding.etCcBillingCycle));
        } else if (AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO.equals(selectedLoanType)) {
            d.setBankName(loan.getLenderName());
            d.setJumboMode(selectedJumboMode);
            if (AppConstants.JUMBO_MODE_CUSTOM.equals(selectedJumboMode)) {
                d.setProcessingFeesPaise(parsePaise(textOf(binding.etJumboProcessingFees)));
                d.setOtherChargesPaise(parsePaise(textOf(binding.etJumboOtherCharges)));
            } else {
                d.setFixedEmiAmountPaise(emiPaise);
                d.setNumberOfEmis(tenure);
                long manualTotal = parsePaise(textOf(binding.etJumboTotalRepayment));
                d.setTotalRepaymentAmountPaise(manualTotal > 0 ? manualTotal : (emiPaise * Math.max(0, tenure)));
            }
        } else if (AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(selectedLoanType)) {
            d.setInsuranceCompany(loan.getLenderName());
            d.setPolicyName(textOf(binding.etPolicyName));
            d.setPolicyNumber(textOf(binding.etPolicyNumber));
            d.setPolicyHolder(textOf(binding.etPolicyHolder));
            d.setPolicyRepaymentStructure(binding.actvPolicyStructure.getText().toString().trim());
            d.setInterestPaymentFrequency(binding.actvPolicyInterestFreq.getText().toString().trim());
            d.setPrincipalRepaymentFrequency(binding.actvPolicyPrincipalFreq.getText().toString().trim());
        }
        return d;
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private long parsePaise(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 0L;
        try {
            BigDecimal bd = new BigDecimal(raw.trim());
            return bd.compareTo(BigDecimal.ZERO) > 0 ? CurrencyUtils.rupeesToPaise(bd) : 0L;
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private int parseIntSafe(String raw) {
        try {
            return raw.isEmpty() ? 0 : Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
