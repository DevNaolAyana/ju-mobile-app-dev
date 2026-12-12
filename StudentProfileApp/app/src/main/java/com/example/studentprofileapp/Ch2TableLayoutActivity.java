package com.example.studentprofileapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Ch2TableLayoutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ch2_table_layout);

        EditText etRegName = findViewById(R.id.etRegName);
        EditText etRegId = findViewById(R.id.etRegId);
        Spinner spRegDept = findViewById(R.id.spRegDept);
        Button btnRegSubmit = findViewById(R.id.btnRegSubmit);

        String[] departments = {
                "Software Engineering",
                "Computer Science",
                "Information Systems"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                departments
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRegDept.setAdapter(adapter);

        btnRegSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etRegName.getText().toString().trim();
                String id = etRegId.getText().toString().trim();
                String dept = spRegDept.getSelectedItem().toString();
                Toast.makeText(
                        Ch2TableLayoutActivity.this,
                        "Name: " + name + "\nID: " + id + "\nDept: " + dept,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
