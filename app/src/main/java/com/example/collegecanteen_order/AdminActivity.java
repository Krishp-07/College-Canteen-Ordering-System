package com.example.collegecanteen_order;

import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    DatabaseHelperClass db;
    ListView lvFood;
    List<DatabaseHelperClass.Food> foods;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        Toolbar toolbar = findViewById(R.id.toolbarAdmin);
        setSupportActionBar(toolbar);

        db = new DatabaseHelperClass(this);
        lvFood = findViewById(R.id.lvFood);

        refresh();

        lvFood.setOnItemClickListener((p, v, pos, id) -> showFoodDialog(foods.get(pos)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_food) {
            showFoodDialog(null);
            return true;
        } else if (id == R.id.action_view_orders) {
            showOrders();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showOrders() {
        startActivity(new android.content.Intent(this, AdminOrdersActivity.class));
    }

    private void refresh() {
        foods = db.getAllFood();
        lvFood.setAdapter(new FoodAdapter());
    }

    private class FoodAdapter extends ArrayAdapter<DatabaseHelperClass.Food> {
        public FoodAdapter() {
            super(AdminActivity.this, R.layout.item_admin_menu, foods);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_admin_menu, parent, false);
            }
            DatabaseHelperClass.Food food = foods.get(position);
            TextView tvHeader = convertView.findViewById(R.id.tvCategoryHeader);
            TextView tvName = convertView.findViewById(R.id.tvFoodName);
            TextView tvPrice = convertView.findViewById(R.id.tvFoodPrice);
            View ivEdit = convertView.findViewById(R.id.ivEdit);

            // Logic to show/hide category header
            if (position == 0 || !food.category.equals(foods.get(position - 1).category)) {
                tvHeader.setVisibility(View.VISIBLE);
                tvHeader.setText(food.category);
            } else {
                tvHeader.setVisibility(View.GONE);
            }

            tvName.setText(food.name);
            tvPrice.setText("Rs " + food.price);

            ivEdit.setOnClickListener(v -> showFoodDialog(food));

            return convertView;
        }
    }

    private void showFoodDialog(DatabaseHelperClass.Food f) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);

        EditText etName = new EditText(this);
        etName.setHint("Food name");
        EditText etPrice = new EditText(this);
        etPrice.setHint("Price");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        
        android.widget.Spinner spCategory = new android.widget.Spinner(this);
        String[] categories = {"Drinks", "Chaat & Street Food", "Bakery Items", "Frankie & Maggi", "Sandwiches & Burgers"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spCategory.setAdapter(catAdapter);

        box.addView(etName);
        box.addView(etPrice);
        box.addView(spCategory);

        AlertDialog.Builder b = new AlertDialog.Builder(this).setView(box).setNegativeButton("Cancel", null);

        if (f == null) {
            b.setTitle("Add Food Item").setPositiveButton("Add", (d, w) -> {
                if (valid(etName, etPrice)) {
                    if (db.addFood(etName.getText().toString().trim(), Double.parseDouble(etPrice.getText().toString()), spCategory.getSelectedItem().toString())) {
                        refresh();
                    } else {
                        Toast.makeText(this, "Item with this name already exists", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            etName.setText(f.name);
            etPrice.setText(String.valueOf(f.price));
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(f.category)) {
                    spCategory.setSelection(i);
                    break;
                }
            }
            b.setTitle("Update / Delete Item")
                    .setPositiveButton("Update", (d, w) -> {
                        if (valid(etName, etPrice)) {
                            db.updateFood(f.id, etName.getText().toString().trim(), Double.parseDouble(etPrice.getText().toString()), spCategory.getSelectedItem().toString());
                            refresh();
                        }
                    })
                    .setNeutralButton("Delete", (d, w) -> { db.deleteFood(f.id); refresh(); });
        }
        b.show();
    }

    private boolean valid(EditText n, EditText p) {
        if (n.getText().toString().trim().isEmpty() || p.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}
