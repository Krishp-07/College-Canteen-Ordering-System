package com.example.collegecanteen_order;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class UserOrderHistoryActivity extends AppCompatActivity {

    DatabaseHelperClass db;
    ListView lvOrders;
    List<DatabaseHelperClass.Order> orders;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_order_history);

        Toolbar toolbar = findViewById(R.id.toolbarUserOrders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        userId = getIntent().getIntExtra("userId", -1);
        db = new DatabaseHelperClass(this);
        lvOrders = findViewById(R.id.lvOrders);
        refresh();
    }

    private void refresh() {
        orders = db.getOrderHistory(userId);
        lvOrders.setAdapter(new OrderAdapter());
    }

    private class OrderAdapter extends ArrayAdapter<DatabaseHelperClass.Order> {
        public OrderAdapter() {
            super(UserOrderHistoryActivity.this, R.layout.item_user_order, orders);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_user_order, parent, false);
            }
            DatabaseHelperClass.Order order = orders.get(position);

            TextView tvDetails = convertView.findViewById(R.id.tvOrderDetails);
            TextView tvItems = convertView.findViewById(R.id.tvOrderItems);
            TextView tvStatus = convertView.findViewById(R.id.tvStatus);

            tvDetails.setText("Order #" + order.id + " (" + order.date + ")\nTotal: Rs " + order.total);
            tvItems.setText(order.items);
            tvStatus.setText("Status: " + order.status);

            if ("Pending".equals(order.status)) {
                tvStatus.setTextColor(android.graphics.Color.parseColor("#FFA500"));
            } else if ("Accepted".equals(order.status)) {
                tvStatus.setTextColor(android.graphics.Color.parseColor("#0000FF"));
            } else if ("Ready".equals(order.status)) {
                tvStatus.setTextColor(android.graphics.Color.parseColor("#800080"));
            } else if ("Delivered".equals(order.status)) {
                tvStatus.setTextColor(android.graphics.Color.parseColor("#008000"));
            }

            return convertView;
        }
    }
}