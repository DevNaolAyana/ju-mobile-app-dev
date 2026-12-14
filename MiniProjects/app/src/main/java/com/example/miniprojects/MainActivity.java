package com.example.miniprojects;

import android.content.Intent;
import android.os.Bundle;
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

        bindLauncher(R.id.btnProject1, Project1TipSplitterActivity.class);
        bindLauncher(R.id.btnProject2, Project2GpaCalculatorActivity.class);
        bindLauncher(R.id.btnProject3, Project3WordCounterActivity.class);
        bindLauncher(R.id.btnProject4, Project4TempConverterActivity.class);
        bindLauncher(R.id.btnProject5, Project5BmiCalculatorActivity.class);
    }

    private void bindLauncher(int buttonId, Class<?> destinationActivity) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, destinationActivity)));
    }
}
