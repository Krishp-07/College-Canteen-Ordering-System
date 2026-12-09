package com.example.collegecanteen_order;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class UserInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        Toolbar toolbar = findViewById(R.id.toolbarUserInfo);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        int userId = getIntent().getIntExtra("userId", -1);
        DatabaseHelperClass db = new DatabaseHelperClass(this);
        String[] details = db.getUserDetails(userId);

        TextView tvId = findViewById(R.id.tvUserId);
        TextView tvName = findViewById(R.id.tvUserName);
        TextView tvPhone = findViewById(R.id.tvUserPhone);

        tvId.setText("#" + userId);
        tvName.setText(details[0]);
        tvPhone.setText(details[1]);
    }
}