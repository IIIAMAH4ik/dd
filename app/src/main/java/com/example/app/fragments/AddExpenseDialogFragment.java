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
import com.example.app.models.Expense;
import com.example.app.utils.CurrencyUtils;
import com.example.app.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * DialogFragment для добавления и редактирования расходов
 */
public class AddExpenseDialogFragment extends DialogFragment {

    private static final String TAG = "AddExpenseDialog";
    private static final String ARG_EXPENSE = "expense";

    private EditText etAmount;
    private Spinner spCategory;
    private EditText etDescription;
    private EditText etDate;
    private EditText etTime;

    private DatabaseHelper databaseHelper;
    private List<Category> categories;
    private Expense editingExpense;

    private OnExpenseAddedListener listener;

    /**
     * Интерфейс для прослушивания добавления расхода
     */
    public interface OnExpenseAddedListener {
        void onExpenseAdded(Expense expense);
    }

    public static AddExpenseDialogFragment newInstance(Expense expense) {
        AddExpenseDialogFragment fragment = new AddExpenseDialogFragment();
        if (expense != null) {
            Bundle args = new Bundle();
            args.putSerializable(ARG_EXPENSE, expense);
            fragment.setArguments(args);
        }
        return fragment;
    }

    public static AddExpenseDialogFragment newInstance() {
        return newInstance(null);
    }

    public void setListener(OnExpenseAddedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        databaseHelper = new DatabaseHelper(getContext());
        categories = databaseHelper.getAllCategories();

        if (getArguments() != null) {
            editingExpense = (Expense) getArguments().getSerializable(ARG_EXPENSE);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        // Инфлейтим макет формы
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_expense, null);

        // Инициализируем элементы формы
        etAmount = view.findViewById(R.id.et_amount);
        spCategory = view.findViewById(R.id.sp_category);
        etDescription = view.findViewById(R.id.et_description);
        etDate = view.findViewById(R.id.et_date);
        etTime = view.findViewById(R.id.et_time);

        // Если редактируем, заполняем поля
        if (editingExpense != null) {
            etAmount.setText(String.valueOf(editingExpense.getAmount()));
            etDescription.setText(editingExpense.getDescription());
            etDate.setText(editingExpense.getDate());
            etTime.setText(editingExpense.getTime());
        } else {
            // Установка текущей даты и времени
            etDate.setText(DateTimeUtils.getCurrentDate());
            etTime.setText(DateTimeUtils.getCurrentTime());
        }

        // прикрепляем выборщики даты/времени
        etDate.setOnClickListener(v -> showDatePicker(etDate));
        etTime.setOnClickListener(v -> showTimePicker(etTime));

        // Настройка Spinner для категорий
        setupCategorySpinner();

        // Создание диалога
        builder.setView(view)
                .setTitle(editingExpense != null ? "Редактировать расход" : "Добавить расход")
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    if (validateForm()) {
                        saveExpense();
                    }
                })
                .setNegativeButton("Отмена", null);

        return builder.create();
    }

    /**
     * Настраивает Spinner для выбора категории
     */
    private void setupCategorySpinner() {
        List<String> categoryNames = new ArrayList<>();
        for (Category category : categories) {
            categoryNames.add(category.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        // Если редактируем, выбираем текущую категорию
        if (editingExpense != null) {
            int position = getCategoryPositionById(editingExpense.getCategoryId());
            spCategory.setSelection(position);
        }
    }

    /**
     * Получает позицию категории по ID
     */
    private int getCategoryPositionById(int categoryId) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == categoryId) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Валидирует форму
     */
    private boolean validateForm() {
        String amountStr = etAmount.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(getContext(), R.string.error_amount_required, Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!CurrencyUtils.isValidAmount(amountStr)) {
            Toast.makeText(getContext(), R.string.error_invalid_amount, Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /**
     * Показать диалог выбора даты
     */
    private void showDatePicker(final EditText target) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        android.app.DatePickerDialog dialog = new android.app.DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    target.setText(formatted);
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    /**
     * Показать диалог выбора времени
     */
    private void showTimePicker(final EditText target) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        android.app.TimePickerDialog dialog = new android.app.TimePickerDialog(
                getContext(),
                (view, hourOfDay, minute) -> {
                    String formatted = String.format("%02d:%02d", hourOfDay, minute);
                    target.setText(formatted);
                },
                cal.get(java.util.Calendar.HOUR_OF_DAY),
                cal.get(java.util.Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    /**
     * Сохраняет расход в БД
     */
    private void saveExpense() {
        Category selectedCategory = categories.get(spCategory.getSelectedItemPosition());
        double amount = CurrencyUtils.parseAmount(etAmount.getText().toString());
        String description = etDescription.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        Expense expense;

        if (editingExpense != null) {
            // Обновляем существующий расход
            editingExpense.setAmount(amount);
            editingExpense.setCategoryId(selectedCategory.getId());
            editingExpense.setCategoryName(selectedCategory.getName());
            editingExpense.setDescription(description);
            editingExpense.setDate(date);
            editingExpense.setTime(time);

            databaseHelper.updateExpense(editingExpense);
            expense = editingExpense;
            Toast.makeText(getContext(), R.string.success_expense_updated, Toast.LENGTH_SHORT).show();
        } else {
            // Создаем новый расход
            expense = new Expense(
                    amount,
                    selectedCategory.getId(),
                    selectedCategory.getName(),
                    description,
                    date,
                    time
            );

            long id = databaseHelper.addExpense(expense);
            expense.setId((int) id);
            Toast.makeText(getContext(), R.string.success_expense_added, Toast.LENGTH_SHORT).show();
        }

        // Уведомляем слушателя
        if (listener != null) {
            listener.onExpenseAdded(expense);
        }

        dismiss();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
