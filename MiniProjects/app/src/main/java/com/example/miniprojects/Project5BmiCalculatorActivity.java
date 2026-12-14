package com.example.miniprojects;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Project5BmiCalculatorActivity extends AppCompatActivity {

    private EditText etWeightKg;
    private EditText etHeightCm;
    private TextView tvBmiError;
    private TextView tvBmiValue;
    private TextView tvBmiCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_project5_bmi_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etWeightKg = findViewById(R.id.etWeightKg);
        etHeightCm = findViewById(R.id.etHeightCm);
        tvBmiError = findViewById(R.id.tvBmiError);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        Button btnCalculateBmi = findViewById(R.id.btnCalculateBmi);

        btnCalculateBmi.setOnClickListener(v -> calculateBmi());
    }

    private void calculateBmi() {
        etWeightKg.setError(null);
        etHeightCm.setError(null);
        tvBmiError.setVisibility(View.GONE);

        Double weightKg = parsePositiveNumber(etWeightKg, "Weight (kg)");
        if (weightKg == null) {
            return;
        }

        Double heightCm = parsePositiveNumber(etHeightCm, "Height (cm)");
        if (heightCm == null) {
            return;
        }

        double heightMeters = heightCm / 100.0;
        if (heightMeters <= 0.0) {
            showError(etHeightCm, "Height must be greater than zero.");
            return;
        }

        double bmi = weightKg / (heightMeters * heightMeters);
        tvBmiValue.setText(String.format(Locale.US, "BMI: %.1f", bmi));

        String category;
        int categoryColorRes;
        if (bmi < 18.5) {
            category = "Underweight";
            categoryColorRes = R.color.bmi_underweight;
        } else if (bmi < 25.0) {
            category = "Normal weight";
            categoryColorRes = R.color.bmi_normal;
        } else if (bmi < 30.0) {
            category = "Overweight";
            categoryColorRes = R.color.bmi_overweight;
        } else {
            category = "Obesity";
            categoryColorRes = R.color.bmi_obesity;
        }

        tvBmiCategory.setText(String.format(Locale.US, "Category: %s", category));
        tvBmiCategory.setTextColor(ContextCompat.getColor(this, categoryColorRes));
    }

    private Double parsePositiveNumber(EditText field, String label) {
        String raw = field.getText().toString().trim();
        if (raw.isEmpty()) {
            showError(field, label + " cannot be blank.");
            return null;
        }

        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            showError(field, label + " must be a valid number.");
            return null;
        }

        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            showError(field, label + " must be greater than zero.");
            return null;
        }

        return value;
    }

    private void showError(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
        tvBmiError.setText(message);
        tvBmiError.setVisibility(View.VISIBLE);
        tvBmiValue.setText("BMI: --");
        tvBmiCategory.setText("Category: --");
        tvBmiCategory.setTextColor(ContextCompat.getColor(this, R.color.card_text_secondary));
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
