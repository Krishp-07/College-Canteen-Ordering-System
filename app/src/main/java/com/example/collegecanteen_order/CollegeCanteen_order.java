package com.example.collegecanteen_order;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class CollegeCanteen_order extends AppCompatActivity {

    DatabaseHelperClass db;
    ListView lvMenu;
    List<DatabaseHelperClass.Food> menu;
    int userId;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_college_canteen_order);

        Toolbar toolbar = findViewById(R.id.toolbarUser);
        setSupportActionBar(toolbar);

        db = new DatabaseHelperClass(this);
        userId = getIntent().getIntExtra("userId", -1);
        String[] details = db.getUserDetails(userId);
        username = details[1];

        lvMenu = findViewById(R.id.lvMenu);

        // View Menu
        menu = db.getAllFood();
        lvMenu.setAdapter(new MenuAdapter());

        // Select Food -> Show Popup
        lvMenu.setOnItemClickListener((p, v, pos, id) -> showAddToCartPopup(menu.get(pos)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu m) {
        getMenuInflater().inflate(R.menu.user_menu, m);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_cart) {
            showCart();
            return true;
        } else if (id == R.id.action_order_history) {
            showHistory();
            return true;
        } else if (id == R.id.action_user_info) {
            android.content.Intent i = new android.content.Intent(this, UserInfoActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class MenuAdapter extends ArrayAdapter<DatabaseHelperClass.Food> {
        public MenuAdapter() {
            super(CollegeCanteen_order.this, R.layout.item_user_menu, menu);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_user_menu, parent, false);
            }
            DatabaseHelperClass.Food food = menu.get(position);
            TextView tvHeader = convertView.findViewById(R.id.tvCategoryHeader);
            TextView tvName = convertView.findViewById(R.id.tvFoodName);
            TextView tvPrice = convertView.findViewById(R.id.tvFoodPrice);

            // Logic to show/hide category header
            if (position == 0 || !food.category.equals(menu.get(position - 1).category)) {
                tvHeader.setVisibility(View.VISIBLE);
                tvHeader.setText(food.category);
            } else {
                tvHeader.setVisibility(View.GONE);
            }

            tvName.setText(food.name);
            tvPrice.setText("Rs " + food.price);

            return convertView;
        }
    }

    private void showAddToCartPopup(DatabaseHelperClass.Food food) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_to_cart);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // make it wide
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvName = dialog.findViewById(R.id.tvPopupName);
        TextView tvPrice = dialog.findViewById(R.id.tvPopupPrice);
        TextView tvQty = dialog.findViewById(R.id.tvQty);
        TextView tvTotal = dialog.findViewById(R.id.tvPopupTotal);
        android.widget.ImageButton btnMinus = dialog.findViewById(R.id.btnMinus);
        android.widget.ImageButton btnPlus = dialog.findViewById(R.id.btnPlus);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnAddCart = dialog.findViewById(R.id.btnAddCart);

        tvName.setText(food.name);
        tvPrice.setText("Price: Rs " + food.price);

        final int[] qty = {1};
        Runnable updateAmount = () -> {
            tvQty.setText(String.valueOf(qty[0]));
            tvTotal.setText("Rs " + (food.price * qty[0]));
        };
        updateAmount.run();

        btnMinus.setOnClickListener(v -> {
            if (qty[0] > 1) {
                qty[0]--;
                updateAmount.run();
            }
        });

        btnPlus.setOnClickListener(v -> {
            qty[0]++;
            updateAmount.run();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAddCart.setOnClickListener(v -> {
            db.addToCart(userId, food.id, qty[0]);
            Toast.makeText(this, qty[0] + "x " + food.name + " added to cart", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    // View Cart -> Place Order -> Save Order -> Confirmation
    private void showCart() {
        List<String> lines = db.getCartLines(userId);
        if (lines.isEmpty()) { Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show(); return; }

        String msg = TextUtilsJoin(lines) + "\n\nTotal: Rs " + db.getCartTotal(userId);
        new AlertDialog.Builder(this)
                .setTitle("Your Cart")
                .setMessage(msg)
                .setPositiveButton("Place Order", (d, w) -> {
                    long orderId = db.placeOrder(userId);
                    new AlertDialog.Builder(this)
                            .setTitle("Order Confirmed")
                            .setMessage("Your order #" + orderId + " has been placed successfully!")
                            .setPositiveButton("OK", null).show();
                })
                .setNeutralButton("Clear Cart", (d, w) -> db.clearCart(userId))
                .setNegativeButton("Close", null)
                .show();
    }

    // Order History
    private void showHistory() {
        android.content.Intent i = new android.content.Intent(this, UserOrderHistoryActivity.class);
        i.putExtra("userId", userId);
        startActivity(i);
    }

    private String TextUtilsJoin(List<String> list) {
        return android.text.TextUtils.join("\n\n", list);
    }
}