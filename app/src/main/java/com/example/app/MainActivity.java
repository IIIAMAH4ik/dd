package com.example.app;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import com.example.app.data.DatabaseHelper;

/**
 * Главная активность приложения Expense Tracker
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Инициализируем БД
        initDatabase();
    }

    /**
     * Инициализирует базу данных
     */
    private void initDatabase() {
        try {
            databaseHelper = new DatabaseHelper(this);
            Log.d(TAG, "БД инициализирована успешно");
        } catch (Exception e) {
            Log.e(TAG, "Ошибка при инициализации БД: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
