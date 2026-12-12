package com.example.studentprofileapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Ch1StudentProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ch1_student_profile);

        Button btnShow = findViewById(R.id.btnShow);
        TextView tvResult = findViewById(R.id.tvResult);

        btnShow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvResult.setText(
                        "Name: Alice Johnson\n"
                                + "Student ID: STU-2024-001\n"
                                + "Department: Software Engineering\n"
                                + "University: Tech University"
                );
                tvResult.setVisibility(View.VISIBLE);
            }
        });
    }
}
