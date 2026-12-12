package com.example.studentprofileapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Ch2ThreeListenersActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText etA;
    private EditText etB;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ch2_three_listeners);

        etA = findViewById(R.id.etA);
        etB = findViewById(R.id.etB);
        tvResult = findViewById(R.id.tvResult);

        Button btnAdd1 = findViewById(R.id.btnAdd1);
        Button btnAdd2 = findViewById(R.id.btnAdd2);

        // 1. Anonymous Inner Class
        btnAdd1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                computeAndDisplaySum();
            }
        });

        // 2. Activity Implements OnClickListener
        btnAdd2.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnAdd2) {
            computeAndDisplaySum();
        }
    }

    // 3. XML android:onClick="addNumbers"
    public void addNumbers(View v) {
        computeAndDisplaySum();
    }

    private void computeAndDisplaySum() {
        String strA = etA.getText().toString().trim();
        String strB = etB.getText().toString().trim();
        if (strA.isEmpty() || strB.isEmpty()) {
            Toast.makeText(this, "Please enter both numbers", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int a = Integer.parseInt(strA);
            int b = Integer.parseInt(strB);
            tvResult.setText("Result: " + (a + b));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid integers", Toast.LENGTH_SHORT).show();
        }
    }
}
