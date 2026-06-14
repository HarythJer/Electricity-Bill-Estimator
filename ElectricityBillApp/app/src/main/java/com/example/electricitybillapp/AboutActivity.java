package com.example.electricitybillapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private Button btnBack;
    private TextView tvGitHubLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        btnBack = findViewById(R.id.btnBack);
        tvGitHubLink = findViewById(R.id.tvGitHubLink);

        // Student Information - YOUR REAL INFO
        TextView tvFullName = findViewById(R.id.tvFullName);
        TextView tvStudentId = findViewById(R.id.tvStudentId);
        TextView tvCourse = findViewById(R.id.tvCourse);

        // ✅ Updated with your information
        tvFullName.setText("Full Name: Harith Irfan Bin Nor Haridan");
        tvStudentId.setText("Student ID: 2024764563");
        tvCourse.setText("Course: CS240 5C");

        // Set your GitHub repository URL (update with your actual GitHub URL)
        tvGitHubLink.setText("https://github.com/YOUR_USERNAME/ElectricityBillApp");

        btnBack.setOnClickListener(v -> finish());
    }
}