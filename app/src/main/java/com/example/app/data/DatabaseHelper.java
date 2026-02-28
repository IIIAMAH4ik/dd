package com.example.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.app.models.Category;
import com.example.app.models.Expense;

import java.util.ArrayList;
import java.util.List;

/**
 * Помощник для работы с базой данных SQLite
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // Константы для БД
    private static final String DATABASE_NAME = "expense_tracker.db";
    private static final int DATABASE_VERSION = 1;
    
    // Таблица категорий
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_CATEGORY_ID = "id";
    public static final String COLUMN_CATEGORY_NAME = "name";
    public static final String COLUMN_CATEGORY_COLOR = "color";
    public static final String COLUMN_CATEGORY_ICON = "icon";
    
    // Таблица расходов
    public static final String TABLE_EXPENSES = "expenses";
    public static final String COLUMN_EXPENSE_ID = "id";
    public static final String COLUMN_EXPENSE_AMOUNT = "amount";
    public static final String COLUMN_EXPENSE_CATEGORY_ID = "category_id";
    public static final String COLUMN_EXPENSE_CATEGORY_NAME = "category_name";
    public static final String COLUMN_EXPENSE_DESCRIPTION = "description";
    public static final String COLUMN_EXPENSE_DATE = "date";
    public static final String COLUMN_EXPENSE_TIME = "time";
    public static final String COLUMN_EXPENSE_RECEIPT_PATH = "receipt_path";
    public static final String COLUMN_EXPENSE_TIMESTAMP = "timestamp";
    
    // SQL запросы для создания таблиц
    private static final String CREATE_CATEGORIES_TABLE = 
            "CREATE TABLE " + TABLE_CATEGORIES + " (" +
            COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE, " +
            COLUMN_CATEGORY_COLOR + " TEXT, " +
            COLUMN_CATEGORY_ICON + " TEXT" +
            ")";
    
    private static final String CREATE_EXPENSES_TABLE =
            "CREATE TABLE " + TABLE_EXPENSES + " (" +
            COLUMN_EXPENSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_EXPENSE_AMOUNT + " REAL NOT NULL, " +
            COLUMN_EXPENSE_CATEGORY_ID + " INTEGER NOT NULL, " +
            COLUMN_EXPENSE_CATEGORY_NAME + " TEXT NOT NULL, " +
            COLUMN_EXPENSE_DESCRIPTION + " TEXT, " +
            COLUMN_EXPENSE_DATE + " TEXT NOT NULL, " +
            COLUMN_EXPENSE_TIME + " TEXT, " +
            COLUMN_EXPENSE_RECEIPT_PATH + " TEXT, " +
            COLUMN_EXPENSE_TIMESTAMP + " INTEGER NOT NULL, " +
            "FOREIGN KEY(" + COLUMN_EXPENSE_CATEGORY_ID + ") REFERENCES " +
            TABLE_CATEGORIES + "(" + COLUMN_CATEGORY_ID + ")" +
            ")";
    
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создаем таблицы
        db.execSQL(CREATE_CATEGORIES_TABLE);
        db.execSQL(CREATE_EXPENSES_TABLE);
        
        // Добавляем категории по умолчанию
        insertDefaultCategories(db);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Удаляем старые таблицы
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        
        // Создаем новые
        onCreate(db);
    }
    
    /**
     * Вставляет категории по умолчанию
     */
    private void insertDefaultCategories(SQLiteDatabase db) {
        Category[] defaultCategories = {
            new Category("Еда", "#FF6B6B", "🍔"),
            new Category("Транспорт", "#4ECDC4", "🚗"),
            new Category("Жилье", "#45B7D1", "🏠"),
            new Category("Развлечения", "#FFA07A", "🎬"),
            new Category("Здоровье", "#98D8C8", "⚕️"),
            new Category("Образование", "#6C5CE7", "📚"),
            new Category("Одежда", "#FD79A8", "👕"),
            new Category("Коммунальные услуги", "#FDCB6E", "💡"),
            new Category("Прочее", "#B2BEB5", "📌")
        };
        
        for (Category category : defaultCategories) {
            addCategory(db, category);
        }
    }
    
    /**
     * Добавляет категорию в БД
     */
    public long addCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        return addCategory(db, category);
    }
    
    private long addCategory(SQLiteDatabase db, Category category) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY_NAME, category.getName());
        values.put(COLUMN_CATEGORY_COLOR, category.getColor());
        values.put(COLUMN_CATEGORY_ICON, category.getIcon());
        
        return db.insert(TABLE_CATEGORIES, null, values);
    }
    
    /**
     * Получает все категории
     */
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selectQuery = "SELECT * FROM " + TABLE_CATEGORIES + " ORDER BY " + COLUMN_CATEGORY_NAME;
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Category category = new Category(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_COLOR)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ICON))
                );
                categories.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return categories;
    }
    
    /**
     * Добавляет расход в БД
     */
    public long addExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_EXPENSE_AMOUNT, expense.getAmount());
        values.put(COLUMN_EXPENSE_CATEGORY_ID, expense.getCategoryId());
        values.put(COLUMN_EXPENSE_CATEGORY_NAME, expense.getCategoryName());
        values.put(COLUMN_EXPENSE_DESCRIPTION, expense.getDescription());
        values.put(COLUMN_EXPENSE_DATE, expense.getDate());
        values.put(COLUMN_EXPENSE_TIME, expense.getTime());
        values.put(COLUMN_EXPENSE_RECEIPT_PATH, expense.getReceiptPath());
        values.put(COLUMN_EXPENSE_TIMESTAMP, System.currentTimeMillis());
        
        return db.insert(TABLE_EXPENSES, null, values);
    }
    
    /**
     * Получает все расходы (отсортированы по дате - новые сверху)
     */
    public List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES + 
                           " ORDER BY " + COLUMN_EXPENSE_TIMESTAMP + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Expense expense = new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_RECEIPT_PATH)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIMESTAMP))
                );
                expenses.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return expenses;
    }
    
    /**
     * Получает расходы за определённую дату
     */
    public List<Expense> getExpensesByDate(String date) {
        List<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES + 
                           " WHERE " + COLUMN_EXPENSE_DATE + " = '" + date + "'" +
                           " ORDER BY " + COLUMN_EXPENSE_TIME;
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Expense expense = new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_RECEIPT_PATH)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIMESTAMP))
                );
                expenses.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return expenses;
    }
    
    /**
     * Получает расходы по категории
     */
    public List<Expense> getExpensesByCategory(int categoryId) {
        List<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selectQuery = "SELECT * FROM " + TABLE_EXPENSES + 
                           " WHERE " + COLUMN_EXPENSE_CATEGORY_ID + " = " + categoryId +
                           " ORDER BY " + COLUMN_EXPENSE_TIMESTAMP + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Expense expense = new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_RECEIPT_PATH)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIMESTAMP))
                );
                expenses.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return expenses;
    }

    /**
     * Получает расходы с возможностью фильтрации по диапазону дат и категории
     * Если startDate или endDate равны null, то соответствующее условие не применяется.
     * Если categoryId <= 0, фильтрация по категории не выполняется.
     */
    public List<Expense> getFilteredExpenses(String startDate, String endDate, int categoryId) {
        List<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selectQuery = new StringBuilder("SELECT * FROM " + TABLE_EXPENSES);
        boolean whereAdded = false;

        if (startDate != null && endDate != null) {
            selectQuery.append(" WHERE ")
                       .append(COLUMN_EXPENSE_DATE)
                       .append(" BETWEEN '")
                       .append(startDate)
                       .append("' AND '")
                       .append(endDate)
                       .append("'");
            whereAdded = true;
        }

        if (categoryId > 0) {
            if (whereAdded) {
                selectQuery.append(" AND ");
            } else {
                selectQuery.append(" WHERE ");
                whereAdded = true;
            }
            selectQuery.append(COLUMN_EXPENSE_CATEGORY_ID)
                       .append(" = ")
                       .append(categoryId);
        }

        selectQuery.append(" ORDER BY ")
                   .append(COLUMN_EXPENSE_TIMESTAMP)
                   .append(" DESC");

        Cursor cursor = db.rawQuery(selectQuery.toString(), null);
        
        if (cursor.moveToFirst()) {
            do {
                Expense expense = new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_RECEIPT_PATH)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TIMESTAMP))
                );
                expenses.add(expense);
            } while (cursor.moveToNext());
        }
        cursor.close();
        
        return expenses;
    }
    
    /**
     * Получает сумму расходов за месяц
     */
    public double getTotalExpenseForMonth(String year, String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT SUM(" + COLUMN_EXPENSE_AMOUNT + ") FROM " + TABLE_EXPENSES +
                      " WHERE strftime('%Y', " + COLUMN_EXPENSE_DATE + ") = '" + year + "'" +
                      " AND strftime('%m', " + COLUMN_EXPENSE_DATE + ") = '" + month + "'";
        
        Cursor cursor = db.rawQuery(query, null);
        double total = 0;
        
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        
        return total;
    }
    
    /**
     * Удаляет расход по ID
     */
    public void deleteExpense(int expenseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSES, COLUMN_EXPENSE_ID + " = ?", 
                 new String[]{String.valueOf(expenseId)});
    }

    /**
     * Возвращает список сумм по категориям (опционально за диапазон)
     */
    public List<com.example.app.models.CategoryTotal> getTotalsByCategory(String startDate, String endDate) {
        List<com.example.app.models.CategoryTotal> results = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder();
        query.append("SELECT ")
             .append(COLUMN_EXPENSE_CATEGORY_ID).append(", ")
             .append(COLUMN_EXPENSE_CATEGORY_NAME).append(", SUM(")
             .append(COLUMN_EXPENSE_AMOUNT).append(") as total " )
             .append("FROM ").append(TABLE_EXPENSES);

        boolean whereAdded = false;
        if (startDate != null && endDate != null) {
            query.append(" WHERE ")
                 .append(COLUMN_EXPENSE_DATE)
                 .append(" BETWEEN '")
                 .append(startDate).append("' AND '")
                 .append(endDate).append("'");
            whereAdded = true;
        }

        query.append(" GROUP BY ")
             .append(COLUMN_EXPENSE_CATEGORY_ID)
             .append(" ORDER BY total DESC");

        Cursor cursor = db.rawQuery(query.toString(), null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double total = cursor.getDouble(2);
                results.add(new com.example.app.models.CategoryTotal(id, name, total));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return results;
    }
    
    /**
     * Обновляет расход
     */
    public void updateExpense(Expense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_EXPENSE_AMOUNT, expense.getAmount());
        values.put(COLUMN_EXPENSE_CATEGORY_ID, expense.getCategoryId());
        values.put(COLUMN_EXPENSE_CATEGORY_NAME, expense.getCategoryName());
        values.put(COLUMN_EXPENSE_DESCRIPTION, expense.getDescription());
        values.put(COLUMN_EXPENSE_DATE, expense.getDate());
        values.put(COLUMN_EXPENSE_TIME, expense.getTime());
        values.put(COLUMN_EXPENSE_RECEIPT_PATH, expense.getReceiptPath());
        
        db.update(TABLE_EXPENSES, values, COLUMN_EXPENSE_ID + " = ?",
                 new String[]{String.valueOf(expense.getId())});
    }
    
    /**
     * Закрывает БД
     */
    @Override
    public synchronized void close() {
        super.close();
    }
}
