package com.example.collegecanteen_order;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelperClass extends SQLiteOpenHelper {

    public static class Food {
        public int id; public String name; public double price; public String category;
        public Food(int id, String name, double price, String category) { 
            this.id = id; this.name = name; this.price = price; this.category = category; 
        }
        @Override public String toString() { return name + "  -  Rs " + price; }
    }

    public static class Order {
        public int id;
        public String username;
        public double total;
        public String date;
        public String status;
        public String items;
    }

    // Version 6 for category support and Name support in users
    public DatabaseHelperClass(Context c) { super(c, "canteen.db", null, 6); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, username TEXT UNIQUE, password TEXT, role TEXT)");
        db.execSQL("CREATE TABLE food_items(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE, price REAL, category TEXT)");
        db.execSQL("CREATE TABLE cart(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, food_id INTEGER, qty INTEGER)");
        db.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, total REAL, date TEXT, status TEXT DEFAULT 'Pending')");
        db.execSQL("CREATE TABLE order_details(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, food_name TEXT, qty INTEGER, price REAL)");

        // default admin
        db.execSQL("INSERT INTO users(name,username,password,role) VALUES('Administrator','admin','admin123','ADMIN')");
        
        // Sample menu grouped by categories
        insertSampleFood(db, "☕ Tea", 10, "Drinks");
        insertSampleFood(db, "☕ Coffee", 25, "Drinks");
        insertSampleFood(db, "🥤 Cold Drink", 30, "Drinks");
        insertSampleFood(db, "🥤 Lassi", 40, "Drinks");
        insertSampleFood(db, "🥤 Milkshake", 70, "Drinks");
        insertSampleFood(db, "🍹 Fresh Juice", 50, "Drinks");

        insertSampleFood(db, "🥟 Samosa", 15, "Chaat & Street Food");
        insertSampleFood(db, "🍔 Vada Pav", 20, "Chaat & Street Food");
        insertSampleFood(db, "🌯 Masala Dosa", 60, "Chaat & Street Food");
        insertSampleFood(db, "🥘 Pav Bhaji", 70, "Chaat & Street Food");
        insertSampleFood(db, "🍛 Chole Bhature", 80, "Chaat & Street Food");

        insertSampleFood(db, "🥐 Patties", 20, "Bakery Items");
        insertSampleFood(db, "🥐 Croissant", 40, "Bakery Items");
        insertSampleFood(db, "🍩 Donut", 50, "Bakery Items");
        insertSampleFood(db, "🍫 Brownie", 60, "Bakery Items");

        insertSampleFood(db, "🍜 Maggi", 35, "Frankie & Maggi");
        insertSampleFood(db, "🍜 Chowmein", 70, "Frankie & Maggi");
        insertSampleFood(db, "🍚 Fried Rice", 90, "Frankie & Maggi");

        insertSampleFood(db, "🥪 Sandwich", 40, "Sandwiches & Burgers");
        insertSampleFood(db, "🍔 Burger", 50, "Sandwiches & Burgers");
        insertSampleFood(db, "🍕 Pizza", 120, "Sandwiches & Burgers");
        insertSampleFood(db, "🍟 French Fries", 60, "Sandwiches & Burgers");
    }

    private void insertSampleFood(SQLiteDatabase db, String name, double price, String category) {
        db.execSQL("INSERT OR IGNORE INTO food_items(name,price,category) VALUES('" + name + "', " + price + ", '" + category + "')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS food_items");
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS order_details");
        onCreate(db);
    }

    // ---------- Login / Register ----------
    public boolean registerUser(String name, String user, String pass) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("username", user); v.put("password", pass); v.put("role", "STUDENT");
        return getWritableDatabase().insert("users", null, v) != -1;
    }

    /** returns {id, role} or null */
    public String[] login(String user, String pass) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, role FROM users WHERE username=? AND password=?", new String[]{user, pass});
        String[] r = null;
        if (c.moveToFirst()) r = new String[]{c.getString(0), c.getString(1)};
        c.close();
        return r;
    }

    public String[] getUserDetails(int userId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT name, username FROM users WHERE id=?", new String[]{String.valueOf(userId)});
        String[] details = new String[]{"User", "N/A"};
        if (c.moveToFirst()) {
            details[0] = c.getString(0);
            details[1] = c.getString(1);
        }
        c.close();
        return details;
    }

    // ---------- Admin: menu management ----------
    public boolean addFood(String name, double price, String category) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("price", price); v.put("category", category);
        long result = getWritableDatabase().insertWithOnConflict("food_items", null, v, SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }

    public void updateFood(int id, String name, double price, String category) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("price", price); v.put("category", category);
        getWritableDatabase().update("food_items", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteFood(int id) {
        getWritableDatabase().delete("food_items", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Food> getAllFood() {
        List<Food> list = new ArrayList<>();
        // Group and order by category for easy display
        Cursor c = getReadableDatabase().rawQuery("SELECT id,name,price,category FROM food_items ORDER BY category, name", null);
        while (c.moveToNext()) {
            list.add(new Food(c.getInt(0), c.getString(1), c.getDouble(2), c.getString(3)));
        }
        c.close();
        return list;
    }

    // ---------- Student: cart ----------
    public void addToCart(int userId, int foodId, int qtyToAdd) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id, qty FROM cart WHERE user_id=? AND food_id=?",
                new String[]{String.valueOf(userId), String.valueOf(foodId)});
        if (c.moveToFirst()) {
            db.execSQL("UPDATE cart SET qty=? WHERE id=?", new Object[]{c.getInt(1) + qtyToAdd, c.getInt(0)});
        } else {
            ContentValues v = new ContentValues();
            v.put("user_id", userId); v.put("food_id", foodId); v.put("qty", qtyToAdd);
            db.insert("cart", null, v);
        }
        c.close();
    }

    public List<String> getCartLines(int userId) {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT f.name, c.qty, f.price FROM cart c JOIN food_items f ON c.food_id=f.id WHERE c.user_id=?",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext())
            list.add(c.getString(0) + " x" + c.getInt(1) + " = Rs " + (c.getInt(1) * c.getDouble(2)));
        c.close();
        return list;
    }

    public double getCartTotal(int userId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT SUM(c.qty * f.price) FROM cart c JOIN food_items f ON c.food_id=f.id WHERE c.user_id=?",
                new String[]{String.valueOf(userId)});
        double t = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return t;
    }

    public void clearCart(int userId) {
        getWritableDatabase().delete("cart", "user_id=?", new String[]{String.valueOf(userId)});
    }

    // ---------- Place order ----------
    public long placeOrder(int userId) {
        double total = getCartTotal(userId);
        if (total <= 0) return -1;
        SQLiteDatabase db = getWritableDatabase();
        String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        ContentValues o = new ContentValues();
        o.put("user_id", userId); o.put("total", total); o.put("date", date); o.put("status", "Pending");
        long orderId = db.insert("orders", null, o);

        Cursor c = db.rawQuery(
                "SELECT f.name, c.qty, f.price FROM cart c JOIN food_items f ON c.food_id=f.id WHERE c.user_id=?",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            ContentValues d = new ContentValues();
            d.put("order_id", orderId); d.put("food_name", c.getString(0));
            d.put("qty", c.getInt(1)); d.put("price", c.getDouble(2));
            db.insert("order_details", null, d);
        }
        c.close();
        clearCart(userId);
        return orderId;
    }

    // ---------- Order history ----------
    private String orderItems(long orderId) {
        StringBuilder sb = new StringBuilder();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT food_name, qty FROM order_details WHERE order_id=?", new String[]{String.valueOf(orderId)});
        while (c.moveToNext()) sb.append(c.getString(0)).append(" x").append(c.getInt(1)).append(", ");
        c.close();
        return sb.length() > 2 ? sb.substring(0, sb.length() - 2) : "";
    }

    public List<Order> getOrderHistory(int userId) {
        List<Order> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, total, date, status FROM orders WHERE user_id=? ORDER BY id DESC", new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            Order o = new Order();
            o.id = c.getInt(0);
            o.total = c.getDouble(1);
            o.date = c.getString(2);
            o.status = c.getString(3);
            if (o.status == null) o.status = "Pending";
            o.items = orderItems(o.id);
            list.add(o);
        }
        c.close();
        return list;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT o.id, u.username, o.total, o.date, o.status FROM orders o JOIN users u ON o.user_id=u.id ORDER BY o.id DESC", null);
        while (c.moveToNext()) {
            Order o = new Order();
            o.id = c.getInt(0);
            o.username = c.getString(1);
            o.total = c.getDouble(2);
            o.date = c.getString(3);
            o.status = c.getString(4);
            if (o.status == null) o.status = "Pending";
            o.items = orderItems(o.id);
            list.add(o);
        }
        c.close();
        return list;
    }

    public void updateOrderStatus(int orderId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        getWritableDatabase().update("orders", v, "id=?", new String[]{String.valueOf(orderId)});
    }
}