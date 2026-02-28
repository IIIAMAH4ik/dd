package com.example.app.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.adapters.ExpenseAdapter;
import com.example.app.data.DatabaseHelper;
import com.example.app.models.Expense;
import com.example.app.utils.CurrencyUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.app.fragments.FilterDialogFragment;
import com.example.app.fragments.StatsFragment;

import java.util.List;

/**
 * Фрагмент со списком расходов
 */
public class ExpenseListFragment extends Fragment implements ExpenseAdapter.OnExpenseClickListener {

    private static final String TAG = "ExpenseListFragment";

    private RecyclerView rvExpenses;
    private TextView tvTotalAmount;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddExpense;

    private DatabaseHelper databaseHelper;
    private ExpenseAdapter expenseAdapter;
    private List<Expense> expenses;
    
    // параметры фильтра
    private String filterStartDate;
    private String filterEndDate;
    private int filterCategoryId;

    public ExpenseListFragment() {
        // Нужно для обработки меню
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expense_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация UI элементов
        rvExpenses = view.findViewById(R.id.rv_expenses);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        fabAddExpense = view.findViewById(R.id.fab_add_expense);

        // Инициализация БД
        databaseHelper = new DatabaseHelper(getContext());

        // Загружаем расходы
        loadExpenses();

        // Настройка RecyclerView
        setupRecyclerView();

        // Клик на кнопку добавления
        fabAddExpense.setOnClickListener(v -> showAddExpenseDialog());
    }

    @Override
    public void onCreateOptionsMenu(android.view.Menu menu, android.view.MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.menu_expense_list, menu);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (id == R.id.action_stats) {
            // Переходим на фрагмент статистики
            StatsFragment stats = new StatsFragment();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, stats)
                    .addToBackStack(null)
                    .commit();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Отображает диалог фильтрации
     */
    private void showFilterDialog() {
        FilterDialogFragment dialog = new FilterDialogFragment();
        dialog.setListener((start, end, catId) -> {
            filterStartDate = start;
            filterEndDate = end;
            filterCategoryId = catId;
            loadExpenses();
            expenseAdapter.updateExpenses(expenses);
            updateUI();
        });
        dialog.show(getParentFragmentManager(), "filter");
    }

    /**
     * Загружает расходы из БД
     */
    private void loadExpenses() {
        try {
            if (filterStartDate != null || filterCategoryId > 0) {
                expenses = databaseHelper.getFilteredExpenses(filterStartDate, filterEndDate, filterCategoryId);
            } else {
                expenses = databaseHelper.getAllExpenses();
            }
            Log.d(TAG, "Загружено расходов: " + expenses.size());
            updateUI();
        } catch (Exception e) {
            Log.e(TAG, "Ошибка при загрузке расходов: " + e.getMessage());
            Toast.makeText(getContext(), "Ошибка при загрузке данных", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Настраивает RecyclerView
     */
    private void setupRecyclerView() {
        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        expenseAdapter = new ExpenseAdapter(getContext(), expenses, this);
        rvExpenses.setAdapter(expenseAdapter);
    }

    /**
     * Обновляет UI (показывает общую сумму, пустое состояние и т.д.)
     */
    private void updateUI() {
        if (expenses.isEmpty()) {
            rvExpenses.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvExpenses.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);

            // Расчет общей суммы
            double total = 0;
            for (Expense expense : expenses) {
                total += expense.getAmount();
            }
            tvTotalAmount.setText("Всего: " + CurrencyUtils.formatCurrency(total));
        }
    }

    /**
     * Показывает диалог добавления расхода
     */
    private void showAddExpenseDialog() {
        AddExpenseDialogFragment dialog = AddExpenseDialogFragment.newInstance();
        dialog.setListener(expense -> {
            loadExpenses();
            expenseAdapter.updateExpenses(expenses);
            updateUI();
        });
        dialog.show(getParentFragmentManager(), "addExpense");
    }

    @Override
    public void onExpenseClick(Expense expense) {
        Log.d(TAG, "Клик на расход: " + expense.getDescription());
        Toast.makeText(getContext(), "Клик на: " + expense.getCategoryName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onExpenseDelete(Expense expense) {
        // Показываем диалог подтверждения удаления
        new AlertDialog.Builder(getContext())
                .setTitle("Удалить расход?")
                .setMessage("Это действие нельзя отменить")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    databaseHelper.deleteExpense(expense.getId());
                    loadExpenses();
                    expenseAdapter.updateExpenses(expenses);
                    updateUI();
                    Toast.makeText(getContext(), "Расход удален", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onExpenseEdit(Expense expense) {
        Log.d(TAG, "Редактирование расхода: " + expense.getDescription());
        AddExpenseDialogFragment dialog = AddExpenseDialogFragment.newInstance(expense);
        dialog.setListener(updatedExpense -> {
            loadExpenses();
            expenseAdapter.updateExpenses(expenses);
            updateUI();
        });
        dialog.show(getParentFragmentManager(), "editExpense");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
