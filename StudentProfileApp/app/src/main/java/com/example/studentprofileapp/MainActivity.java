package com.example.studentprofileapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupDemoButton(R.id.btnDemo1, Ch1HelloWorldActivity.class);
        setupDemoButton(R.id.btnDemo2, Ch1StudentProfileActivity.class);
        setupDemoButton(R.id.btnDemo3, Ch2LinearLoginActivity.class);
        setupDemoButton(R.id.btnDemo4, Ch2RelativeLoginActivity.class);
        setupDemoButton(R.id.btnDemo5, Ch2ConstraintLoginActivity.class);
        setupDemoButton(R.id.btnDemo6, Ch2FrameLayoutActivity.class);
        setupDemoButton(R.id.btnDemo7, Ch2TableLayoutActivity.class);
        setupDemoButton(R.id.btnDemo8, Ch2GridLayoutActivity.class);
        setupDemoButton(R.id.btnDemo9, Ch2WidgetsActivity.class);
        setupDemoButton(R.id.btnDemo10, Ch2ButtonToastActivity.class);
        setupDemoButton(R.id.btnDemo11, Ch2LoginValidationActivity.class);
        setupDemoButton(R.id.btnDemo12, Ch2ThreeListenersActivity.class);
        setupDemoButton(R.id.btnDemo13, Ch2ResponsiveScrollActivity.class);
    }

    private void setupDemoButton(int buttonId, final Class<?> targetActivity) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, targetActivity);
                startActivity(intent);
            }
        });
    }
}
