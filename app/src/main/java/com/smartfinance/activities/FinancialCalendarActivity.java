package com.smartfinance.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartfinance.R;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.databinding.ActivityFinancialCalendarBinding;
import com.smartfinance.databinding.ItemCalendarDayBinding;
import com.smartfinance.utils.AppExecutors;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinancialCalendarActivity extends AppCompatActivity {

    private ActivityFinancialCalendarBinding binding;
    private YearMonth displayedMonth;
    private final Map<LocalDate, List<EmiScheduleEntity>> emiByDate = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFinancialCalendarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarCalendar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarCalendar.setNavigationOnClickListener(v -> finish());

        displayedMonth = YearMonth.from(DateUtils.today(AppConstants.DEFAULT_TIMEZONE));
        binding.rvCalendarGrid.setLayoutManager(new GridLayoutManager(this, 7));

        binding.btnPrevMonth.setOnClickListener(v -> { displayedMonth = displayedMonth.minusMonths(1); renderMonth(); });
        binding.btnNextMonth.setOnClickListener(v -> { displayedMonth = displayedMonth.plusMonths(1); renderMonth(); });

        loadAllEmis();
    }

    private void loadAllEmis() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { renderMonth(); return; }
        ZoneId zone = DateUtils.resolveZoneId(AppConstants.DEFAULT_TIMEZONE);
        AppExecutors.getInstance().diskIO().execute(() -> {
            List<EmiScheduleEntity> all = AppDatabase.getInstance(this).emiScheduleDao().getAllPendingSync(user.getUid());
            Map<LocalDate, List<EmiScheduleEntity>> grouped = new HashMap<>();
            for (EmiScheduleEntity e : all) {
                LocalDate d = Instant.ofEpochMilli(e.dueDate).atZone(zone).toLocalDate();
                grouped.computeIfAbsent(d, k -> new ArrayList<>()).add(e);
            }
            AppExecutors.getInstance().mainThread().execute(() -> {
                emiByDate.clear();
                emiByDate.putAll(grouped);
                renderMonth();
            });
        });
    }

    private void renderMonth() {
        binding.tvCalendarMonthTitle.setText(displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        List<LocalDate> days = new ArrayList<>();
        int daysInMonth = displayedMonth.lengthOfMonth();
        for (int d = 1; d <= daysInMonth; d++) {
            days.add(displayedMonth.atDay(d));
        }
        binding.rvCalendarGrid.setAdapter(new DayAdapter(days));
    }

    private class DayAdapter extends RecyclerView.Adapter<DayAdapter.VH> {
        private final List<LocalDate> days;
        DayAdapter(List<LocalDate> days) { this.days = days; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemCalendarDayBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            LocalDate date = days.get(position);
            holder.binding.tvCalDayNumber.setText(String.valueOf(date.getDayOfMonth()));

            List<EmiScheduleEntity> items = emiByDate.get(date);
            int bgColor = R.color.status_neutral_bg;
            int textColor = R.color.status_neutral;
            if (items != null && !items.isEmpty()) {
                boolean hasOverdue = false;
                boolean hasUpcoming = false;
                for (EmiScheduleEntity e : items) {
                    if (AppConstants.EMI_STATUS_OVERDUE.equals(e.status)) hasOverdue = true;
                    else if (!AppConstants.EMI_STATUS_PAID.equals(e.status)) hasUpcoming = true;
                }
                if (hasOverdue) { bgColor = R.color.status_overdue_bg; textColor = R.color.status_overdue; }
                else if (hasUpcoming) { bgColor = R.color.status_upcoming_bg; textColor = R.color.status_upcoming; }
                else { bgColor = R.color.status_paid_bg; textColor = R.color.status_paid; }
            }
            holder.binding.tvCalDayNumber.setBackgroundColor(ContextCompat.getColor(FinancialCalendarActivity.this, bgColor));
            holder.binding.tvCalDayNumber.setTextColor(ContextCompat.getColor(FinancialCalendarActivity.this, textColor));

            holder.itemView.setOnClickListener(v -> {
                if (items == null || items.isEmpty()) {
                    binding.tvSelectedDateDetails.setText(date + ": No payments scheduled.");
                    return;
                }
                StringBuilder sb = new StringBuilder("Payments on " + date + ":

");
                for (EmiScheduleEntity e : items) {
                    sb.append("Installment #").append(e.installmentNumber)
                            .append(" • ").append(e.status)
                            .append(" • Due: ").append(CurrencyUtils.formatPaise(e.remainingAmountPaise, AppConstants.DEFAULT_CURRENCY))
                            .append("
");
                }
                binding.tvSelectedDateDetails.setText(sb.toString());
            });
        }

        @Override
        public int getItemCount() { return days.size(); }

        class VH extends RecyclerView.ViewHolder {
            final ItemCalendarDayBinding binding;
            VH(ItemCalendarDayBinding b) { super(b.getRoot()); this.binding = b; }
        }
    }
}
