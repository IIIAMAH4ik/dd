package com.example.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.models.CategoryTotal;
import com.example.app.utils.CurrencyUtils;

import java.util.List;

/**
 * Адаптер для отображения сумм по категориям
 */
public class CategoryTotalAdapter extends RecyclerView.Adapter<CategoryTotalAdapter.TotalViewHolder> {

    private Context context;
    private List<CategoryTotal> totals;

    public CategoryTotalAdapter(Context context, List<CategoryTotal> totals) {
        this.context = context;
        this.totals = totals;
    }

    @NonNull
    @Override
    public TotalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_total, parent, false);
        return new TotalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TotalViewHolder holder, int position) {
        CategoryTotal total = totals.get(position);
        holder.bind(total);
    }

    @Override
    public int getItemCount() {
        return totals != null ? totals.size() : 0;
    }

    public void updateTotals(List<CategoryTotal> newTotals) {
        this.totals = newTotals;
        notifyDataSetChanged();
    }

    class TotalViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvTotalAmount;

        public TotalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
        }

        void bind(CategoryTotal total) {
            tvCategoryName.setText(total.getCategoryName());
            tvTotalAmount.setText(CurrencyUtils.formatCurrency(total.getTotalAmount()));
        }
    }
}
