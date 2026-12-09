package com.example.collegecanteen_order;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class AdminOrdersActivity extends AppCompatActivity {

    DatabaseHelperClass db;
    ListView lvOrders;
    List<DatabaseHelperClass.Order> orders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        Toolbar toolbar = findViewById(R.id.toolbarAdminOrders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        db = new DatabaseHelperClass(this);
        lvOrders = findViewById(R.id.lvOrders);
        refresh();
    }

    private void refresh() {
        orders = db.getAllOrders();
        lvOrders.setAdapter(new OrderAdapter());
    }

    private class OrderAdapter extends ArrayAdapter<DatabaseHelperClass.Order> {
        public OrderAdapter() {
            super(AdminOrdersActivity.this, R.layout.item_admin_order, orders);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_admin_order, parent, false);
            }
            DatabaseHelperClass.Order order = orders.get(position);

            TextView tvDetails = convertView.findViewById(R.id.tvOrderDetails);
            TextView tvItems = convertView.findViewById(R.id.tvOrderItems);
            Button btnStatus = convertView.findViewById(R.id.btnStatus);

            tvDetails.setText("Order #" + order.id + " by " + order.username + " (" + order.date + ")\nTotal: Rs " + order.total);
            tvItems.setText(order.items);
            btnStatus.setText(order.status);

            // Change button color based on status
            if ("Pending".equals(order.status)) {
                btnStatus.setTextColor(android.graphics.Color.parseColor("#FFA500"));
            } else if ("Accepted".equals(order.status)) {
                btnStatus.setTextColor(android.graphics.Color.parseColor("#0000FF"));
            } else if ("Ready".equals(order.status)) {
                btnStatus.setTextColor(android.graphics.Color.parseColor("#800080"));
            } else if ("Delivered".equals(order.status)) {
                btnStatus.setTextColor(android.graphics.Color.parseColor("#008000"));
            }

            btnStatus.setOnClickListener(v -> {
                String[] statuses = {"Pending", "Accepted", "Ready", "Delivered"};
                new AlertDialog.Builder(AdminOrdersActivity.this)
                        .setTitle("Update Status")
                        .setItems(statuses, (dialog, which) -> {
                            db.updateOrderStatus(order.id, statuses[which]);
                            refresh();
                        }).show();
            });

            return convertView;
        }
    }
}