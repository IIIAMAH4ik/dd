package com.example.app.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import com.example.app.R;
import com.example.app.adapters.CategoryTotalAdapter;
import com.example.app.data.DatabaseHelper;
import com.example.app.models.CategoryTotal;

import java.util.List;

/**
 * Фрагмент для отображения статистики расходов по категориям
 */
public class StatsFragment extends Fragment {

    private static final String TAG = "StatsFragment";

    private RecyclerView rvTotals;
    private CategoryTotalAdapter adapter;
    private PieChart pieChart;

    private DatabaseHelper databaseHelper;

    public StatsFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvTotals = view.findViewById(R.id.rv_category_totals);
        rvTotals.setLayoutManager(new LinearLayoutManager(getContext()));

        pieChart = view.findViewById(R.id.chart_categories);
        configureChart();

        databaseHelper = new DatabaseHelper(getContext());
        loadTotals();
    }

    private void loadTotals() {
        try {
            List<CategoryTotal> totals = databaseHelper.getTotalsByCategory(null, null);
            adapter = new CategoryTotalAdapter(getContext(), totals);
            rvTotals.setAdapter(adapter);

            // обновляем диаграмму
            updateChart(totals);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка при загрузке статистики: " + e.getMessage());
            Toast.makeText(getContext(), "Не удалось получить статистику", Toast.LENGTH_SHORT).show();
        }
    }

    private void configureChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("По категориям");
        pieChart.setEntryLabelTextSize(12f);
        pieChart.setCenterTextSize(14f);
    }

    private void updateChart(List<CategoryTotal> totals) {
        List<PieEntry> entries = new java.util.ArrayList<>();
        for (CategoryTotal t : totals) {
            // CategoryTotal exposes getTotalAmount(), not getTotal()
            entries.add(new PieEntry((float) t.getTotalAmount(), t.getCategoryName()));
        }
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        PieData data = new PieData(dataSet);
        data.setValueTextSize(12f);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
