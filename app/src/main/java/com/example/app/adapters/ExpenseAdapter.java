package com.example.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.models.Expense;
import com.example.app.utils.CurrencyUtils;
import com.example.app.utils.DateTimeUtils;

import java.util.List;

/**
 * Адаптер для отображения списка расходов в RecyclerView
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private Context context;
    private List<Expense> expenses;
    private OnExpenseClickListener listener;

    /**
     * Интерфейс для прослушивания клликов по элементам списка
     */
    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
        void onExpenseDelete(Expense expense);
        void onExpenseEdit(Expense expense);
    }

    public ExpenseAdapter(Context context, List<Expense> expenses, OnExpenseClickListener listener) {
        this.context = context;
        this.expenses = expenses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses != null ? expenses.size() : 0;
    }

    /**
     * Обновляет список расходов
     */
    public void updateExpenses(List<Expense> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder для элемента расхода
     */
    public class ExpenseViewHolder extends RecyclerView.ViewHolder {

        private TextView tvAmount;
        private TextView tvCategory;
        private TextView tvDescription;
        private TextView tvDate;
        private TextView tvTime;
        private ImageView ivCategory;
        private ImageView ivEdit;
        private ImageView ivDelete;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tv_expense_amount);
            tvCategory = itemView.findViewById(R.id.tv_expense_category);
            tvDescription = itemView.findViewById(R.id.tv_expense_description);
            tvDate = itemView.findViewById(R.id.tv_expense_date);
            tvTime = itemView.findViewById(R.id.tv_expense_time);
            ivCategory = itemView.findViewById(R.id.iv_category_icon);
            ivEdit = itemView.findViewById(R.id.iv_edit);
            ivDelete = itemView.findViewById(R.id.iv_delete);

            // Клик на элемент
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onExpenseClick(expenses.get(position));
                }
            });

            // Клик на кнопку редактирования
            ivEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onExpenseEdit(expenses.get(position));
                }
            });

            // Клик на кнопку удаления
            ivDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onExpenseDelete(expenses.get(position));
                    removeItem(position);
                }
            });
        }

        public void bind(Expense expense) {
            // Сумма
            tvAmount.setText(CurrencyUtils.formatCurrency(expense.getAmount()));

            // Категория
            tvCategory.setText(expense.getCategoryName());

            // Описание (если есть)
            if (expense.getDescription() != null && !expense.getDescription().isEmpty()) {
                tvDescription.setText(expense.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Дата и время
            tvDate.setText(DateTimeUtils.formatDateForDisplay(expense.getDate()));
            tvTime.setText(expense.getTime());

            // Иконка категории (эмодзи или иконка)
            // Временно устанавливаем текстовое представление
            ivCategory.setContentDescription(expense.getCategoryName());
        }

        private void removeItem(int position) {
            expenses.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, expenses.size());
        }
    }
}
