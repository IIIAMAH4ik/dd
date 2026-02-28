package com.example.app.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.data.DatabaseHelper;
import com.example.app.models.Category;
import com.example.app.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Диалог для фильтрации списка расходов
 */
public class FilterDialogFragment extends DialogFragment {

    private EditText etStartDate;
    private EditText etEndDate;
    private Spinner spCategory;

    private DatabaseHelper databaseHelper;
    private List<Category> categories;

    private OnFilterAppliedListener listener;

    public interface OnFilterAppliedListener {
        void onFilterApplied(String startDate, String endDate, int categoryId);
    }

    public void setListener(OnFilterAppliedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_filter, null);

        etStartDate = view.findViewById(R.id.et_start_date);
        etEndDate = view.findViewById(R.id.et_end_date);
        spCategory = view.findViewById(R.id.sp_filter_category);

        // Установка текущих дат в поля
        etStartDate.setText(DateTimeUtils.getCurrentDate());
        etEndDate.setText(DateTimeUtils.getCurrentDate());

        // Показывать DatePicker при клике
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));

        databaseHelper = new DatabaseHelper(getContext());
        categories = databaseHelper.getAllCategories();

        setupCategorySpinner();

        builder.setView(view)
                .setTitle("Фильтр")
                .setPositiveButton("Применить", (dialog, which) -> applyFilter())
                .setNegativeButton("Сброс", (dialog, which) -> {
                    if (listener != null) {
                        listener.onFilterApplied(null, null, 0);
                    }
                });

        return builder.create();
    }

    private void setupCategorySpinner() {
        List<String> names = new ArrayList<>();
        names.add("Все категории");
        for (Category c : categories) {
            names.add(c.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void applyFilter() {
        String start = etStartDate.getText().toString().trim();
        String end = etEndDate.getText().toString().trim();
        int categoryId = 0;
        int pos = spCategory.getSelectedItemPosition();
        if (pos > 0) {
            categoryId = categories.get(pos - 1).getId();
        }

        if (listener != null) {
            listener.onFilterApplied(start, end, categoryId);
        }
    }

    /**
     * Показывает DatePickerDialog и устанавливает выбранную дату в поле
     */
    private void showDatePicker(final EditText target) {
        long now = System.currentTimeMillis();
        android.app.DatePickerDialog dialog = new android.app.DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    target.setText(formatted);
                },
                java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                java.util.Calendar.getInstance().get(java.util.Calendar.MONTH),
                java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
